package com.kazumaproject.markdownhelperkeyboard.user_dictionary

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.content.edit
import com.kazumaproject.markdownhelperkeyboard.repository.UserDictionaryRepository
import com.kazumaproject.markdownhelperkeyboard.user_dictionary.database.UserWord
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface UserDictionarySyncTarget {
    fun readText(): String?
    fun writeText(content: String)
}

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

    fun scheduleSyncDebounced(delayMs: Long = DEFAULT_DEBOUNCE_MS) {
        if (getConfiguredTreeUri() == null) return
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(delayMs)
            runCatching { syncNow() }
                .onFailure { e -> Timber.e(e, "Auto-sync user dictionary failed") }
        }
    }

    suspend fun syncNow(customTarget: UserDictionarySyncTarget? = null): UserDictionarySyncResult? {
        val target = customTarget ?: getConfiguredTreeUri()?.let {
            SafTreeMarkdownSyncTarget(context, it, SYNC_FILE_NAME)
        } ?: return null

        return syncMutex.withLock {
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

            UserDictionarySyncResult(
                importedCount = toInsert.size,
                totalCount = updatedLocalWords.size,
                updatedRemote = shouldWrite,
            )
        }
    }

    private fun normalizeLineEndings(text: String): String =
        text.replace("\r\n", "\n").replace("\r", "\n").trim()

    companion object {
        private const val PREFS_NAME = "user_dictionary_auto_sync"
        private const val KEY_TREE_URI = "saf_tree_uri"
        private const val SYNC_FILE_NAME = "user_dictionary.md"
        private const val DEFAULT_DEBOUNCE_MS = 2_000L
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
