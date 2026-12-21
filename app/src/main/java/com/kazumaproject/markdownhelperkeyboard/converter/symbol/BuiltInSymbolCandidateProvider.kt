package com.kazumaproject.markdownhelperkeyboard.converter.symbol

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CANDIDATE_TYPE_USER_TEMPLATE
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate

/**
 * 標準辞書バイナリを書き換えずに、よく使う記号・顔文字および
 * 「えーだぶりゅえす → AWS」等の英字略語カナ読みを提供するプロバイダ。
 */
object BuiltInSymbolCandidateProvider {

    private const val BASE_SCORE = 2500

    private val builtInMap: Map<String, List<String>> = mapOf(
        "はーと" to listOf("♡", "♥"),
        "たぬき" to listOf("ᐢ⓿ᴥ⓿ᐢ"),
    )

    private val alphabetReadings: List<Pair<String, String>> = listOf(
        "えいちてぃー" to "HT",
        "だぶりゅー" to "W",
        "だぶりゅう" to "W",
        "だぶりゅ" to "W",
        "えっくす" to "X",
        "あーる" to "R",
        "えいち" to "H",
        "えっち" to "H",
        "きゅー" to "Q",
        "じぇい" to "J",
        "じぇー" to "J",
        "ぜっと" to "Z",
        "でぃー" to "D",
        "てぃー" to "T",
        "えー" to "A",
        "びー" to "B",
        "しー" to "C",
        "いー" to "E",
        "えふ" to "F",
        "じー" to "G",
        "あい" to "I",
        "けい" to "K",
        "けー" to "K",
        "える" to "L",
        "えむ" to "M",
        "えぬ" to "N",
        "えん" to "N",
        "おー" to "O",
        "ぴー" to "P",
        "えす" to "S",
        "ゆー" to "U",
        "ぶい" to "V",
        "わい" to "Y",
    )

    fun decodeAlphabetAbbreviations(reading: String): List<String> {
        if (reading.length < 4 || reading.length > 32) return emptyList()
        val n = reading.length
        val memo = HashMap<Int, List<String>>()

        fun dfs(pos: Int, count: Int): List<String> {
            if (pos == n) return if (count in 2..8) listOf("") else emptyList()
            if (count >= 8) return emptyList()
            val key = pos * 16 + count
            memo[key]?.let { return it }

            val results = LinkedHashSet<String>()
            for ((kana, letter) in alphabetReadings) {
                if (reading.startsWith(kana, pos)) {
                    for (suffix in dfs(pos + kana.length, count + 1)) {
                        results.add(letter + suffix)
                        if (results.size >= 4) break
                    }
                }
                if (results.size >= 4) break
            }
            return results.toList().also { memo[key] = it }
        }

        return dfs(0, 0)
    }

    fun generate(reading: String): List<Candidate> {
        if (reading.isEmpty()) return emptyList()
        val len = reading.length.coerceAtMost(UByte.MAX_VALUE.toInt()).toUByte()
        val merged = LinkedHashSet<String>()
        builtInMap[reading]?.let { merged.addAll(it) }
        for ((key, symbols) in builtInMap) {
            if (key != reading && key.startsWith(reading)) {
                merged.addAll(symbols)
            }
        }
        merged.addAll(decodeAlphabetAbbreviations(reading))
        if (merged.isEmpty()) return emptyList()

        return merged.mapIndexed { index, text ->
            Candidate(
                string = text,
                type = CANDIDATE_TYPE_USER_TEMPLATE,
                length = len,
                score = BASE_SCORE + index,
                yomi = reading,
            )
        }
    }
}
