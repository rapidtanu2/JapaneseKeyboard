package com.kazumaproject.markdownhelperkeyboard.converter.engine

import com.kazumaproject.hiraToKata
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate
import com.kazumaproject.markdownhelperkeyboard.converter.graph.GraphBuilder

private data class PredictionToken(
    val dictionary: TripleDictionaryData,
    val reading: String,
    val posTableIndex: Short,
    val nodeId: Int,
    val score: Int,
)

internal fun predictSystemDictionaryCandidates(
    input: String,
    config: PredictionConfig,
    systemDictionary: TripleDictionaryData,
    systemUserDictionary: TripleDictionaryData?,
): List<Candidate> {
    val maxReadingLength = config.maxJapanesePredictionReadingLength(input.length)
        ?: return emptyList()
    val limit = config.normalizedSystemCandidateLimit
    val systemSelected = ArrayList<PredictionToken>(limit)
    val userSelected = ArrayList<PredictionToken>(limit)

    fun collect(
        dictionary: TripleDictionaryData,
        target: ArrayList<PredictionToken>,
        effectiveMaxReadingLength: Int,
        filterTruncatedSystemFragments: Boolean,
        isExternalUserDictionary: Boolean,
    ) {
        dictionary.yomiTrie.forEachPredictiveMatch(
            prefix = input,
            maxReadingLength = effectiveMaxReadingLength,
            lbsIndex = dictionary.succinctBitVectorLBSYomi,
            leafIndex = dictionary.succinctBitVectorIsLeafYomi,
        ) { reading, termId ->
            if (reading.length == input.length) return@forEachPredictiveMatch
            val readingEndsWithNo = filterTruncatedSystemFragments && reading.endsWith('の')
            val penalty = if (isExternalUserDictionary) {
                config.completionPenalty(
                    input.length,
                    reading.length,
                    penaltyPerCharacter = 500,
                    longInputFlatPenalty = 1_500,
                )
            } else {
                config.completionPenalty(input.length, reading.length)
            }
            dictionary.tokenArray.forEachDictionaryByYomiTermId(
                termId,
                dictionary.succinctBitVectorTokenArray,
            ) { pos, cost, nodeId ->
                if (readingEndsWithNo && nodeId >= 0) {
                    val posInt = pos.toInt()
                    val leftId = dictionary.tokenArray.leftIds[posInt]
                    val rightId = dictionary.tokenArray.rightIds[posInt]
                    if (leftId == 1924.toShort() && rightId == 1924.toShort()) {
                        val surface = dictionary.tangoTrie.getLetter(nodeId, dictionary.succinctBitVectorTangoLBS)
                        if (GraphBuilder.isTruncatedPos1924NoFragment(leftId, rightId, surface, reading)) {
                            return@forEachDictionaryByYomiTermId
                        }
                    }
                }
                val score = cost.toInt() + penalty
                if (target.size == limit && score >= target.last().score) {
                    return@forEachDictionaryByYomiTermId
                }
                // Insert after earlier ties to preserve trie order and the system/user dictionary order.
                var insertion = target.size
                while (insertion > 0 && score < target[insertion - 1].score) insertion--
                if (target.size == limit) target.removeAt(limit - 1)
                target.add(insertion, PredictionToken(dictionary, reading, pos, nodeId, score))
            }
        }
    }

    if (config.systemDictionaryEnabled) {
        collect(
            dictionary = systemDictionary,
            target = systemSelected,
            effectiveMaxReadingLength = maxReadingLength,
            filterTruncatedSystemFragments = true,
            isExternalUserDictionary = false,
        )
    }
    if (config.systemUserDictionaryEnabled && systemUserDictionary != null) {
        collect(
            dictionary = systemUserDictionary,
            target = userSelected,
            effectiveMaxReadingLength = maxOf(maxReadingLength, input.length + 12),
            filterTruncatedSystemFragments = false,
            isExternalUserDictionary = true,
        )
    }

    val selected = (userSelected + systemSelected).sortedBy { it.score }

    // Only the winners need a surface lookup or a Candidate.
    return selected.map { token ->
        val dictionary = token.dictionary
        val pos = token.posTableIndex.toInt()
        Candidate(
            string = when (token.nodeId) {
                -2 -> token.reading
                -1 -> token.reading.hiraToKata()
                else -> dictionary.tangoTrie.getLetter(token.nodeId, dictionary.succinctBitVectorTangoLBS)
            },
            type = 9,
            length = token.reading.length.toUByte(),
            score = token.score,
            leftId = dictionary.tokenArray.leftIds[pos],
            rightId = dictionary.tokenArray.rightIds[pos],
        )
    }
}
