package com.kazumaproject.markdownhelperkeyboard.zeroquery

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CandidateDictionaryOrigin
import com.kazumaproject.markdownhelperkeyboard.learning.LearningStrength
import com.kazumaproject.markdownhelperkeyboard.learning.database.LearnBigramEntity
import com.kazumaproject.markdownhelperkeyboard.repository.CustomZeroQueryRepository
import com.kazumaproject.markdownhelperkeyboard.repository.LearnBigramRepository
import com.kazumaproject.markdownhelperkeyboard.zeroquery.custom.CustomZeroQueryEntry

class ZeroQueryLookupUseCase(
    private val customZeroQueryRepository: CustomZeroQueryRepository,
    private val bundledProviderHolder: LazyZeroQueryProvider,
    private val learnBigramRepository: LearnBigramRepository? = null,
) {
    suspend fun lookup(
        key: String,
        allowLearnedBigram: Boolean = false,
        nowMs: Long = System.currentTimeMillis(),
        learningStrength: LearningStrength = LearningStrength.HIGH,
    ): List<Candidate> {
        if (key.isBlank()) return emptyList()

        val customCandidates = customZeroQueryRepository.lookup(key)
            .map { it.toCandidate() }
        val learnedCandidates = if (allowLearnedBigram && learningStrength.isEnabled && learnBigramRepository != null) {
            learnBigramRepository.lookupZeroQueryNext(
                prevOut = key,
                limit = LearnBigramRepository.DEFAULT_ZERO_QUERY_LIMIT,
                nowMs = nowMs,
                strength = learningStrength,
            ).map { it.toZeroQueryCandidate() }
        } else {
            emptyList()
        }
        val bundledCandidates = bundledProviderHolder.getIfEnabled(enabled = true)
            ?.lookup(key)
            ?.map { it.toCandidate() }
            .orEmpty()

        val seen = LinkedHashSet<String>()
        val merged = (customCandidates + learnedCandidates + bundledCandidates).mapNotNull { candidate ->
            val value = candidate.string
            if (value.isBlank() || !seen.add(value)) {
                null
            } else {
                candidate
            }
        }
        if (merged.isNotEmpty() || !isJapaneseZeroQueryFallbackEligible(key)) {
            return merged
        }
        return DEFAULT_JAPANESE_ZERO_QUERY_FALLBACK.map { suffix ->
            Candidate(
                string = suffix,
                type = ZERO_QUERY_CANDIDATE_TYPE,
                length = suffix.length.coerceAtMost(UByte.MAX_VALUE.toInt()).toUByte(),
                score = 0,
                yomi = suffix,
            )
        }
    }

    private companion object {
        val DEFAULT_JAPANESE_ZERO_QUERY_FALLBACK = listOf(
            "、", "。", "は", "が", "を", "に", "の", "で", "も", "と",
            "から", "まで", "です", "ます", "した", "！", "？",
        )

        fun isJapaneseZeroQueryFallbackEligible(key: String): Boolean {
            if (key.isBlank()) return false
            var index = 0
            while (index < key.length) {
                val cp = key.codePointAt(index)
                val block = Character.UnicodeBlock.of(cp)
                if (
                    block == Character.UnicodeBlock.HIRAGANA ||
                    block == Character.UnicodeBlock.KATAKANA ||
                    block == Character.UnicodeBlock.KATAKANA_PHONETIC_EXTENSIONS ||
                    block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS ||
                    block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A ||
                    block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS ||
                    cp == 0x3005 // 々
                ) {
                    return true
                }
                index += Character.charCount(cp)
            }
            return false
        }
    }
}

private fun CustomZeroQueryEntry.toCandidate(): Candidate =
    Candidate(
        string = candidate,
        type = ZERO_QUERY_CANDIDATE_TYPE,
        length = candidate.length.coerceAtMost(UByte.MAX_VALUE.toInt()).toUByte(),
        score = 0,
        yomi = candidate,
    )

private fun LearnBigramEntity.toZeroQueryCandidate(): Candidate =
    Candidate(
        string = nextOut,
        type = ZERO_QUERY_CANDIDATE_TYPE,
        length = nextOut.length.coerceAtMost(UByte.MAX_VALUE.toInt()).toUByte(),
        score = 0,
        yomi = nextInput.ifEmpty { nextOut },
        dictionaryOrigins = setOf(CandidateDictionaryOrigin.LEARNED_DICTIONARY),
    )
