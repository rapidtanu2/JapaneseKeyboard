package com.kazumaproject.markdownhelperkeyboard.system_user_dictionary

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kazumaproject.markdownhelperkeyboard.converter.engine.KanaKanjiEngine
import com.kazumaproject.markdownhelperkeyboard.repository.SystemUserDictionaryRepository
import com.kazumaproject.markdownhelperkeyboard.system_user_dictionary.database.SystemUserDictionaryEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream
import javax.inject.Inject
import javax.inject.Singleton

data class ExternalDictionaryFeed(
    val id: String,
    val name: String,
    val url: String,
    val enabled: Boolean = false,
    val etag: String? = null,
    val lastUpdatedAt: Long = 0L,
)

data class FeedFetchResult(
    val bytes: ByteArray?,
    val etag: String?,
    val notModified: Boolean,
)

data class FeedSyncSummary(
    val updatedFeeds: Int,
    val importedEntries: Int,
    val skippedFeeds: Int,
    val failedFeeds: Int,
)

fun interface ExternalFeedFetcher {
    fun fetch(url: String, etag: String?): FeedFetchResult
}

/**
 * GitHub Releases 等の外部辞書フィード (TSV / .tsv.gz) を定期取得し、
 * SystemUserDictionary へ取り込んで自動ビルド・即時反映するマネージャ。
 */
@Singleton
class ExternalDictionaryFeedManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: SystemUserDictionaryRepository,
    private val idDefEntryRepository: IdDefEntryRepository,
    private val builder: SystemUserDictionaryBuilder,
    private val kanaKanjiEngine: KanaKanjiEngine,
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val gson = Gson()
    private val syncMutex = Mutex()

    fun getFeeds(): List<ExternalDictionaryFeed> {
        val raw = prefs.getString(KEY_FEEDS_JSON, null)
        if (raw.isNullOrBlank()) {
            return defaultPresetFeeds()
        }
        val saved = runCatching {
            val type = object : TypeToken<List<ExternalDictionaryFeed>>() {}.type
            gson.fromJson<List<ExternalDictionaryFeed>>(raw, type).orEmpty()
        }.getOrElse { return defaultPresetFeeds() }
        val savedIds = saved.mapTo(HashSet()) { it.id }
        val missingPresets = defaultPresetFeeds().filter { it.id !in savedIds }
        return if (missingPresets.isEmpty()) saved else saved + missingPresets
    }

    fun saveFeeds(feeds: List<ExternalDictionaryFeed>) {
        prefs.edit { putString(KEY_FEEDS_JSON, gson.toJson(feeds)) }
    }

    fun setFeedEnabled(id: String, enabled: Boolean) {
        saveFeeds(getFeeds().map { if (it.id == id) it.copy(enabled = enabled) else it })
    }

    fun addCustomFeed(name: String, url: String): ExternalDictionaryFeed {
        val trimmedUrl = url.trim()
        require(trimmedUrl.startsWith("https://")) { "URL must start with https://" }
        val feed = ExternalDictionaryFeed(
            id = "custom_${System.currentTimeMillis()}",
            name = name.trim().ifEmpty { trimmedUrl.substringAfterLast('/').ifEmpty { "カスタム辞書" } },
            url = trimmedUrl,
            enabled = true,
        )
        saveFeeds(getFeeds() + feed)
        return feed
    }

    suspend fun syncEnabledFeeds(
        force: Boolean = false,
        fetcher: ExternalFeedFetcher = HttpExternalFeedFetcher,
    ): FeedSyncSummary = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val feeds = getFeeds().toMutableList()
            val contextResolver = SystemUserDictionaryContextIdResolver(
                idEntries = idDefEntryRepository.getEntries(),
                defaultContextId = DEFAULT_CONTEXT_ID,
            )

            var updatedFeeds = 0
            var importedEntries = 0
            var skippedFeeds = 0
            var failedFeeds = 0

            for (i in feeds.indices) {
                val feed = feeds[i]
                if (!feed.enabled) continue

                val fetched = runCatching {
                    fetcher.fetch(feed.url, if (force) null else feed.etag)
                }.onFailure { e ->
                    Timber.w(e, "Failed to fetch external dictionary feed: ${feed.url}")
                }.getOrNull()

                if (fetched == null) {
                    failedFeeds += 1
                    continue
                }
                if (fetched.notModified || fetched.bytes == null) {
                    skippedFeeds += 1
                    continue
                }

                val parsed = SystemUserDictionaryExternalParser.parse(decompressIfGzip(fetched.bytes))
                if (parsed.entries.isNotEmpty()) {
                    val dbEntries = parsed.entries.map { entry ->
                        val (leftId, rightId) = contextResolver.resolve(entry.posHint)
                        SystemUserDictionaryEntry(
                            yomi = entry.yomi,
                            tango = entry.tango,
                            score = DEFAULT_FEED_SCORE,
                            leftId = leftId,
                            rightId = rightId,
                        )
                    }
                    repository.insertAll(dbEntries)
                    importedEntries += dbEntries.size
                }

                feeds[i] = feed.copy(
                    etag = fetched.etag ?: feed.etag,
                    lastUpdatedAt = System.currentTimeMillis(),
                )
                updatedFeeds += 1
            }

            if (updatedFeeds > 0) {
                saveFeeds(feeds)
                val allForBuild = repository.getAllForBuild()
                builder.build(allForBuild)
                kanaKanjiEngine.loadSystemUserDictionaryFromFiles(context)
            }

            prefs.edit { putLong(KEY_LAST_CHECK_AT, System.currentTimeMillis()) }
            FeedSyncSummary(
                updatedFeeds = updatedFeeds,
                importedEntries = importedEntries,
                skippedFeeds = skippedFeeds,
                failedFeeds = failedFeeds,
            )
        }
    }

    suspend fun syncIfIntervalElapsed(intervalMs: Long = DEFAULT_SYNC_INTERVAL_MS): FeedSyncSummary? {
        val feeds = getFeeds()
        val enabledFeeds = feeds.filter { it.enabled }
        if (enabledFeeds.isEmpty()) return null
        val hasNeverSynced = enabledFeeds.any { it.lastUpdatedAt == 0L }
        val lastCheck = prefs.getLong(KEY_LAST_CHECK_AT, 0L)
        if (!hasNeverSynced && System.currentTimeMillis() - lastCheck < intervalMs) return null
        return syncEnabledFeeds(force = false)
    }

    companion object {
        private const val PREFS_NAME = "external_dictionary_feeds"
        private const val KEY_FEEDS_JSON = "feeds_json"
        private const val KEY_LAST_CHECK_AT = "last_check_at"
        private const val DEFAULT_CONTEXT_ID = 1851
        private const val DEFAULT_FEED_SCORE = 3500
        private const val DEFAULT_SYNC_INTERVAL_MS = 24L * 60L * 60L * 1000L

        fun defaultPresetFeeds(): List<ExternalDictionaryFeed> = listOf(
            ExternalDictionaryFeed(
                id = "english_reading_it",
                name = "IT・AI用語カタカナ英語辞書",
                url = "https://github.com/rapidtanu2/ime-dict-builder/releases/latest/download/english_reading_it.tsv.gz",
                enabled = true,
            ),
            ExternalDictionaryFeed(
                id = "kaomoji_emoji",
                name = "拡張顔文字・絵文字辞書 (CLDR)",
                url = "https://github.com/rapidtanu2/ime-dict-builder/releases/latest/download/kaomoji_emoji.tsv.gz",
                enabled = false,
            ),
            ExternalDictionaryFeed(
                id = "wikidata_anime",
                name = "Wikidata アニメ辞書 (CC0)",
                url = "https://github.com/rapidtanu2/ime-dict-builder/releases/latest/download/wikidata_anime.tsv.gz",
                enabled = false,
            ),
            ExternalDictionaryFeed(
                id = "wikidata_artists",
                name = "Wikidata アーティスト辞書 (CC0)",
                url = "https://github.com/rapidtanu2/ime-dict-builder/releases/latest/download/wikidata_artists.tsv.gz",
                enabled = false,
            ),
            ExternalDictionaryFeed(
                id = "wikidata_it_terms",
                name = "Wikidata IT用語辞書 (CC0)",
                url = "https://github.com/rapidtanu2/ime-dict-builder/releases/latest/download/wikidata_it_terms.tsv.gz",
                enabled = false,
            ),
        )

        fun decompressIfGzip(rawBytes: ByteArray): ByteArray {
            if (rawBytes.size >= 2 && rawBytes[0] == 0x1f.toByte() && rawBytes[1] == 0x8b.toByte()) {
                return GZIPInputStream(ByteArrayInputStream(rawBytes)).use { it.readBytes() }
            }
            return rawBytes
        }
    }
}

private object HttpExternalFeedFetcher : ExternalFeedFetcher {
    override fun fetch(url: String, etag: String?): FeedFetchResult {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "TANUKI-IME/1.0")
            if (!etag.isNullOrBlank()) {
                setRequestProperty("If-None-Match", etag)
            }
        }
        return try {
            val code = conn.responseCode
            when (code) {
                HttpURLConnection.HTTP_NOT_MODIFIED -> FeedFetchResult(null, etag, notModified = true)
                in 200..299 -> {
                    val bytes = conn.inputStream.use { stream: InputStream -> stream.readBytes() }
                    val newEtag = conn.getHeaderField("ETag")
                    FeedFetchResult(bytes, newEtag, notModified = false)
                }
                else -> error("HTTP $code for $url")
            }
        } finally {
            conn.disconnect()
        }
    }
}
