package com.kazumaproject.markdownhelperkeyboard.converter.candidate

import com.kazumaproject.markdownhelperkeyboard.converter.TestEngineFactory
import com.kazumaproject.markdownhelperkeyboard.converter.engine.KanaKanjiEngine
import com.kazumaproject.markdownhelperkeyboard.repository.UserDictionaryRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Regression tests ensuring clean exact-reading dictionary conversions (e.g. `げんこうかむり -> 現行カムリ`)
 * are prioritized ahead of typo/omission candidates (`現行管理`, `原稿管理`, `現行が無理`) even when
 * `n = 4` and the typo candidates have lower raw Viterbi cost.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CleanCandidatePriorityPolicyTest {

    companion object {
        private lateinit var engine: KanaKanjiEngine
        private lateinit var userDict: UserDictionaryRepository

        @BeforeClass
        @JvmStatic
        fun setUpClass() = runBlocking {
            engine = TestEngineFactory.create()
            userDict = mock()
            whenever(userDict.commonPrefixSearchInUserDict(any())).thenReturn(emptyList())
            Unit
        }
    }

    @Test
    fun genkouKamuriPrioritizesCleanCandidateAheadOfTypoCandidates() = runBlocking {
        val candidates = engine.getCandidatesWithoutPrediction(
            input = "げんこうかむり",
            n = 4,
            enabledDictionaryCategories = emptySet(),
            userDictionaryRepository = userDict,
            learnRepository = null,
            isOmissionSearchEnable = true,
            enableTypoCorrectionJapaneseFlick = true,
            typoCorrectionOffsetScore = 7000,
            omissionSearchOffsetScore = 4500,
            beamWidth = 20,
        )
        val surfaces = candidates.map { it.string }
        assertTrue(
            "Expected clean exact-reading candidate at rank #1, got ${candidates.map { "${it.string}(mask=${it.correctionMask},inc=${it.tailIncompleteSignal},score=${it.score})" }}",
            candidates.firstOrNull()?.correctionMask == ConversionCorrection.NONE,
        )
        assertTrue(
            "Expected '現行カムリ' in top 4 candidates, got $surfaces",
            surfaces.contains("現行カムリ"),
        )
    }

    @Test
    fun cleanCandidatePriorityPolicyPromotesCleanCandidateWithinGap() {
        val typo = Candidate(
            string = "現行管理",
            type = 1,
            length = 7u,
            score = 5000,
            correctionMask = ConversionCorrection.JAPANESE_FLICK,
            fullLength = 7,
        )
        val omission = Candidate(
            string = "現行が無理",
            type = 1,
            length = 7u,
            score = 5500,
            correctionMask = ConversionCorrection.OMISSION,
            fullLength = 7,
        )
        val clean = Candidate(
            string = "現行カムリ",
            type = 1,
            length = 7u,
            score = 7200,
            correctionMask = ConversionCorrection.NONE,
            tailIncompleteSignal = false,
            fullLength = 7,
        )
        val result = CleanCandidatePriorityPolicy.prioritize(
            input = "げんこうかむり",
            candidates = listOf(typo, omission, clean),
            targetCount = 4,
        )
        assertEquals("現行カムリ", result.first().string)
    }
}
