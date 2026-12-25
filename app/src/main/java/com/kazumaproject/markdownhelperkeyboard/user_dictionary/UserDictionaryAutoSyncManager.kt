package com.kazumaproject.markdownhelperkeyboard.user_dictionary

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Base64
import androidx.core.content.edit
import com.kazumaproject.markdownhelperkeyboard.repository.UserDictionaryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import timber.log.Timber
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

interface UserDictionarySyncTarget {
    fun readText(): String?
    fun writeText(content: String)
}

data class RemoteEndpointConfig(
    val url: String,
    val bearerToken: String? = null,
)

data class UserDictionarySyncResult(
    val importedCount: Int,
    val totalCount: Int,
    val updatedRemote: Boolean,
)

/**
 * ユーザー辞書の汎用クラウド同期・自動バックアップ管理クラス。
 *
 * SAF (Storage Access Framework) で選択された任意のフォルダ
 * （Google ドライブ / Syncthing / 端末同期フォルダ等）に `user_dictionary.md` を
 * 自動保存し、外部からの追記・更新も安全にマージ取り込みする。
 */
@Singleton
class UserDictionaryAutoSyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: UserDictionaryRepository,
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private var debounceJob: Job? = null

    init {
        repository.setOnDictionaryChangedListener {
            scheduleSyncDebounced()
        }
    }

    fun getConfiguredTreeUri(): Uri? {
        val raw = prefs.getString(KEY_TREE_URI, null) ?: return null
        return runCatching { Uri.parse(raw) }.getOrNull()
    }

    fun setConfiguredTreeUri(uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }.onFailure { e ->
            Timber.w(e, "Failed to persist SAF tree URI permission")
        }
        prefs.edit { putString(KEY_TREE_URI, uri.toString()) }
        scheduleSyncDebounced(delayMs = 200L)
    }

    fun clearConfiguredTreeUri() {
        prefs.edit { remove(KEY_TREE_URI) }
    }

    fun getConfiguredRemoteEndpoint(): RemoteEndpointConfig? {
        val url = prefs.getString(KEY_REMOTE_URL, null)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val token = prefs.getString(KEY_REMOTE_TOKEN, null)?.trim()?.takeIf { it.isNotEmpty() }
        return RemoteEndpointConfig(url = url, bearerToken = token)
    }

    fun setConfiguredRemoteEndpoint(url: String, bearerToken: String?) {
        val cleanUrl = url.trim()
        require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
            "Sync endpoint URL must start with http:// or https://"
        }
        prefs.edit {
            putString(KEY_REMOTE_URL, cleanUrl)
            val cleanToken = bearerToken?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanToken != null) putString(KEY_REMOTE_TOKEN, cleanToken) else remove(KEY_REMOTE_TOKEN)
        }
        scheduleSyncDebounced(delayMs = 200L)
    }

    fun clearConfiguredRemoteEndpoint() {
        prefs.edit {
            remove(KEY_REMOTE_URL)
            remove(KEY_REMOTE_TOKEN)
        }
    }

    fun hasAnyConfiguredTarget(): Boolean =
        getConfiguredTreeUri() != null || getConfiguredRemoteEndpoint() != null

    fun scheduleSyncDebounced(delayMs: Long = DEFAULT_DEBOUNCE_MS) {
        if (!hasAnyConfiguredTarget()) return
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(delayMs)
            runCatching { syncNow() }
                .onFailure { e -> Timber.e(e, "Auto-sync user dictionary failed") }
        }
    }

    suspend fun syncNow(customTarget: UserDictionarySyncTarget? = null): UserDictionarySyncResult? {
        val targets: List<UserDictionarySyncTarget> = if (customTarget != null) {
            listOf(customTarget)
        } else {
            buildList {
                getConfiguredTreeUri()?.let { add(SafTreeMarkdownSyncTarget(context, it, SYNC_FILE_NAME)) }
                getConfiguredRemoteEndpoint()?.let { add(RemoteHttpsMarkdownSyncTarget(it)) }
            }
        }
        if (targets.isEmpty()) return null

        return syncMutex.withLock {
            var totalImported = 0
            var totalCount = 0
            var updatedAnyRemote = false
            for (target in targets) {
                val res = syncSingleTarget(target)
                totalImported += res.importedCount
                totalCount = res.totalCount
                updatedAnyRemote = updatedAnyRemote || res.updatedRemote
            }
            UserDictionarySyncResult(
                importedCount = totalImported,
                totalCount = totalCount,
                updatedRemote = updatedAnyRemote,
            )
        }
    }

    private suspend fun syncSingleTarget(target: UserDictionarySyncTarget): UserDictionarySyncResult {
        val localWords = repository.allWordsSuspend()
        val remoteText = target.readText()
        val remoteWords = if (!remoteText.isNullOrBlank()) {
            UserDictionaryMarkdownCodec.parseMarkdown(remoteText)
        } else {
            emptyList()
        }

        val merged = UserDictionaryMarkdownCodec.mergeUnion(localWords, remoteWords)
        val localKeys = localWords.map { it.reading.trim() to it.word.trim() }.toHashSet()
        val toInsert = merged.filter { (it.reading.trim() to it.word.trim()) !in localKeys }

        if (toInsert.isNotEmpty()) {
            repository.insertAll(toInsert, notifyChange = false)
        }

        val updatedLocalWords = if (toInsert.isNotEmpty()) {
            repository.allWordsSuspend()
        } else {
            localWords
        }

        val newMarkdown = UserDictionaryMarkdownCodec.toMarkdown(updatedLocalWords)
        val shouldWrite = remoteText == null || normalizeLineEndings(remoteText) != normalizeLineEndings(newMarkdown)
        if (shouldWrite) {
            target.writeText(newMarkdown)
        }

        return UserDictionarySyncResult(
            importedCount = toInsert.size,
            totalCount = updatedLocalWords.size,
            updatedRemote = shouldWrite,
        )
    }

    private fun normalizeLineEndings(text: String): String =
        text.replace("\r\n", "\n").replace("\r", "\n").trim()

    companion object {
        private const val PREFS_NAME = "user_dictionary_auto_sync"
        private const val KEY_TREE_URI = "saf_tree_uri"
        private const val KEY_REMOTE_URL = "remote_endpoint_url"
        private const val KEY_REMOTE_TOKEN = "remote_endpoint_token"
        private const val SYNC_FILE_NAME = "user_dictionary.md"
        private const val DEFAULT_DEBOUNCE_MS = 2_000L
    }
}

internal class RemoteHttpsMarkdownSyncTarget(
    private val config: RemoteEndpointConfig,
    private val timeoutMs: Int = 15_000,
) : UserDictionarySyncTarget {

    private var latestGitHubSha: String? = null
    private var isGitHubContentsApi: Boolean = config.url.contains("api.github.com/") && config.url.contains("/contents/")

    override fun readText(): String? {
        val conn = (URL(config.url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Accept", "application/vnd.github+json, text/markdown, text/plain;q=0.9, */*;q=0.8")
            config.bearerToken?.let { setRequestProperty("Authorization", "Bearer $it") }
        }
        return try {
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return null
            }
            if (code !in 200..299) {
                error("HTTP $code reading remote user dictionary")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val trimmed = body.trimStart()
            if (trimmed.startsWith("{")) {
                val json = JSONObject(trimmed)
                if (json.has("content") && json.has("sha")) {
                    isGitHubContentsApi = true
                    latestGitHubSha = json.optString("sha").takeIf { it.isNotBlank() }
                    val rawBase64 = json.getString("content").replace("\n", "")
                    return String(Base64.decode(rawBase64, Base64.DEFAULT), Charsets.UTF_8)
                }
            }
            body
        } finally {
            conn.disconnect()
        }
    }

    override fun writeText(content: String) {
        val payload: ByteArray
        val contentType: String
        if (isGitHubContentsApi) {
            val encoded = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val bodyJson = JSONObject().apply {
                put("message", "chore: sync user_dictionary.md from Tanuki IME")
                put("content", encoded)
                latestGitHubSha?.let { put("sha", it) }
            }
            payload = bodyJson.toString().toByteArray(Charsets.UTF_8)
            contentType = "application/json; charset=utf-8"
        } else {
            payload = content.toByteArray(Charsets.UTF_8)
            contentType = "text/markdown; charset=utf-8"
        }

        val conn = (URL(config.url).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Content-Type", contentType)
            setRequestProperty("Accept", "application/vnd.github+json, application/json, text/plain")
            config.bearerToken?.let { setRequestProperty("Authorization", "Bearer $it") }
        }
        try {
            conn.outputStream.use { it.write(payload) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                error("HTTP $code writing remote user dictionary: $err")
            }
            val respText = conn.inputStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty().trimStart()
            if (isGitHubContentsApi && respText.startsWith("{")) {
                val respJson = JSONObject(respText)
                respJson.optJSONObject("content")?.optString("sha")?.takeIf { it.isNotBlank() }?.let {
                    latestGitHubSha = it
                }
            }
        } finally {
            conn.disconnect()
        }
    }
}

private class SafTreeMarkdownSyncTarget(
    private val context: Context,
    private val treeUri: Uri,
    private val fileName: String,
) : UserDictionarySyncTarget {

    override fun readText(): String? {
        val docUri = findChildDocumentUri() ?: return null
        return context.contentResolver.openInputStream(docUri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        }
    }

    override fun writeText(content: String) {
        val docUri = findChildDocumentUri() ?: createChildDocumentUri()
            ?: error("Failed to create $fileName in SAF tree")
        context.contentResolver.openOutputStream(docUri, "wt")?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
        } ?: error("Failed to open output stream for $docUri")
    }

    private fun findChildDocumentUri(): Uri? {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        )
        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIdx) == fileName) {
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(idIdx))
                }
            }
        }
        return null
    }

    private fun createChildDocumentUri(): Uri? {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
        return DocumentsContract.createDocument(
            context.contentResolver,
            parentDocUri,
            "text/markdown",
            fileName,
        )
    }
}
