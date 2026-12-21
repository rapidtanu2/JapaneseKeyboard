package com.kazumaproject.markdownhelperkeyboard.converter.symbol

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CANDIDATE_TYPE_USER_TEMPLATE
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate

/**
 * 標準辞書バイナリを書き換えずに、よく使う記号・顔文字をデフォルト変換候補として提供するプロバイダ。
 */
object BuiltInSymbolCandidateProvider {

    private const val BASE_SCORE = 2500

    private val builtInMap: Map<String, List<String>> = mapOf(
        "はーと" to listOf("♡", "♥"),
        "たぬき" to listOf("ᐢ⓿ᴥ⓿ᐢ"),
    )

    fun generate(reading: String): List<Candidate> {
        if (reading.isEmpty()) return emptyList()
        val symbols = builtInMap[reading] ?: return emptyList()
        val len = reading.length.coerceAtMost(UByte.MAX_VALUE.toInt()).toUByte()

        return symbols.mapIndexed { index, text ->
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
