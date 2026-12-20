package com.kazumaproject.markdownhelperkeyboard.user_dictionary

import com.kazumaproject.markdownhelperkeyboard.user_dictionary.database.UserWord
import java.util.Locale

/**
 * ユーザー辞書 (UserWord) と汎用 Markdown テーブル / TSV 形式を相互変換するコーデック。
 *
 * `rapidtanu2/data/ime/dictionary.md` 等と互換性のある Markdown テーブル形式:
 * `| 読み | 単語 | 品詞 | メモ |`
 */
object UserDictionaryMarkdownCodec {

    private const val DEFAULT_POS_SCORE = 4000
    private val UNESCAPED_PIPE_REGEX = Regex("""(?<!\\)\|""")

    private val posIndexToName: Map<Int, String> = mapOf(
        0 to "名詞",
        1 to "動詞",
        2 to "形容詞",
        3 to "副詞",
        4 to "助動詞",
        5 to "助詞",
        6 to "感動詞",
        7 to "接続詞",
        8 to "接頭詞",
        9 to "記号",
        10 to "連体詞",
        11 to "その他",
    )

    private val posPatterns: List<Pair<Int, List<String>>> = listOf(
        4 to listOf("助動詞", "auxiliary"),
        3 to listOf("副詞", "adverb"),
        5 to listOf("助詞", "particle"),
        2 to listOf("形容詞", "形容動詞", "adjective"),
        1 to listOf("動詞", "verb"),
        6 to listOf("感動詞", "interjection"),
        7 to listOf("接続詞", "conjunction"),
        8 to listOf("接頭詞", "接頭語", "prefix"),
        9 to listOf("記号", "顔文字", "symbol", "emoticon"),
        10 to listOf("連体詞", "adnominal"),
        11 to listOf("その他", "接尾", "other", "suffix"),
        0 to listOf(
            "名詞", "固有名詞", "人名", "姓", "名", "地名", "地域", "組織",
            "短縮よみ", "サジェストのみ", "noun", "proper", "person", "place", "name", "organization",
        ),
    )

    fun posNameForIndex(posIndex: Int): String = posIndexToName[posIndex] ?: "名詞"

    fun resolvePosIndex(posHint: String?): Int {
        if (posHint.isNullOrBlank()) return 0
        val normalized = posHint.lowercase(Locale.ROOT)
        return posPatterns
            .firstOrNull { (_, keywords) ->
                keywords.any { keyword -> normalized.contains(keyword.lowercase(Locale.ROOT)) }
            }
            ?.first
            ?: 0
    }

    /**
     * ユーザー辞書エントリ一覧を Markdown テーブル形式へ変換する。
     */
    fun toMarkdown(
        words: List<UserWord>,
        title: String = "# ユーザー辞書",
    ): String {
        val sb = StringBuilder()
        sb.append(title).append("\n\n")
        sb.append("| 読み | 単語 | 品詞 | メモ |\n")
        sb.append("| :--- | :--- | :--- | :--- |\n")

        words
            .sortedWith(compareBy<UserWord> { it.reading }.thenBy { it.word })
            .forEach { word ->
                val reading = escapeCell(word.reading.trim())
                val surface = escapeCell(word.word.trim())
                if (reading.isEmpty() || surface.isEmpty()) return@forEach
                val pos = escapeCell(posNameForIndex(word.posIndex))
                sb.append("| ").append(reading)
                    .append(" | ").append(surface)
                    .append(" | ").append(pos)
                    .append(" |  |\n")
            }
        return sb.toString()
    }

    /**
     * Markdown テーブル形式のテキストから UserWord 一覧をパースする。
     */
    fun parseMarkdown(markdown: String): List<UserWord> {
        val lines = markdown
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .split('\n')

        val out = ArrayList<UserWord>()
        val seen = HashSet<String>()

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (!line.startsWith("|")) continue

            val inner = line.removePrefix("|").let {
                if (it.endsWith("|") && !it.endsWith("\\|")) it.dropLast(1) else it
            }
            val cells = UNESCAPED_PIPE_REGEX.split(inner).map { unescapeCell(it.trim()) }
            if (cells.size < 2) continue

            val reading = cells[0]
            val word = cells[1]
            if (reading.isEmpty() || word.isEmpty()) continue
            if (isHeaderOrSeparator(reading, word)) continue

            val posHint = cells.getOrNull(2)
            val key = "$reading\t$word"
            if (!seen.add(key)) continue

            out.add(
                UserWord(
                    id = 0,
                    word = word,
                    reading = reading,
                    posIndex = resolvePosIndex(posHint),
                    posScore = DEFAULT_POS_SCORE,
                ),
            )
        }
        return out
    }

    /**
     * ローカル辞書とリモート辞書を重複なしでマージする（和集合）。
     * リモートが空の場合はローカルを保護するためローカルをそのまま返す。
     */
    fun mergeUnion(
        localWords: List<UserWord>,
        remoteWords: List<UserWord>,
    ): List<UserWord> {
        if (remoteWords.isEmpty()) return localWords

        val merged = LinkedHashMap<Pair<String, String>, UserWord>()
        localWords.forEach { w ->
            merged[w.reading.trim() to w.word.trim()] = w
        }
        remoteWords.forEach { w ->
            val key = w.reading.trim() to w.word.trim()
            if (!merged.containsKey(key)) {
                merged[key] = w
            }
        }
        return merged.values.toList()
    }

    private fun isHeaderOrSeparator(col0: String, col1: String): Boolean {
        if (col0 == "読み" && col1 == "単語") return true
        val sepRegex = Regex("^:?-{2,}:?$")
        return sepRegex.matches(col0) && sepRegex.matches(col1)
    }

    private fun escapeCell(value: String): String =
        value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ")

    private fun unescapeCell(value: String): String =
        value.replace("\\|", "|").replace("\\\\", "\\")
}
