package com.kazumaproject.markdownhelperkeyboard.kana_typo

import com.kazumaproject.markdownhelperkeyboard.converter.TestEngineFactory
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate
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
 * Regression tests ensuring non-kana punctuation characters such as '？' and '！' retain their
 * unknown-node fallback and are not rewritten to kana (e.g. '？' -> 'ん') via spatial priors.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PunctuationUnknownNodeAndTypoGuardTest {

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

    private suspend fun convert(
        reading: String,
        spatialPriors: List<SpatialCharPrior?>? = null,
        n: Int = 4,
    ): List<Candidate> =
        engine.getCandidatesWithoutPrediction(
            input = reading,
            n = n,
            enabledDictionaryCategories = emptySet(),
            userDictionaryRepository = userDict,
            learnRepository = null,
            isOmissionSearchEnable = true,
            enableTypoCorrectionJapaneseFlick = true,
            typoCorrectionOffsetScore = 7000,
            omissionSearchOffsetScore = 4500,
            beamWidth = 20,
            spatialPriors = spatialPriors,
        )

    @Test
    fun trailingQuestionMarkKeepsLiteralPunctuationDespiteSpatialPriorForN() = runBlocking {
        val ambiguousQuestionTowardN = listOf<SpatialCharPrior?>(
            null, // る
            null, // ー
            null, // と
            null, // は
            SpatialCharPrior(
                committedProb = 0.50f,
                alternatives = mapOf("ん" to 0.45f, "を" to 0.30f),
                isCleanCenter = false,
            ), // ？
        )

        val candidates = convert("るーとは？", spatialPriors = ambiguousQuestionTowardN, n = 4)
        val surfaces = candidates.map { it.string }
        assertTrue(
            "Expected 'ルートは？' in top candidates, got $surfaces",
            surfaces.contains("ルートは？"),
        )
        assertEquals(
            "Expected 'ルートは？' at rank #1, got $surfaces",
            "ルートは？",
            surfaces.firstOrNull(),
        )
    }

    @Test
    fun trailingExclamationMarkKeepsLiteralPunctuationDespiteSpatialPriorForN() = runBlocking {
        val ambiguousExclamationTowardN = listOf<SpatialCharPrior?>(
            null, // そ
            null, // れ
            null, // は
            SpatialCharPrior(
                committedProb = 0.50f,
                alternatives = mapOf("ん" to 0.45f, "を" to 0.30f),
                isCleanCenter = false,
            ), // ！
        )

        val candidates = convert("それは！", spatialPriors = ambiguousExclamationTowardN, n = 4)
        val surfaces = candidates.map { it.string }
        assertTrue(
            "Expected 'それは！' in top candidates, got $surfaces",
            surfaces.contains("それは！"),
        )
    }
}
