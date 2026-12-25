package com.kazumaproject.markdownhelperkeyboard.ime_service

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnglishSpaceHelperTest {

    @Test
    fun resolveAutoCorrectReplacesTypoAndApostropheFixesOnly() {
        val typoCandidate = Candidate(string = "the", type = 35, length = 3, score = 100)
        assertEquals(
            "the",
            EnglishSpaceHelper.resolveAutoCorrectText("teh", listOf(typoCandidate), enabled = true)
        )
        assertEquals(
            "teh",
            EnglishSpaceHelper.resolveAutoCorrectText("teh", listOf(typoCandidate), enabled = false)
        )

        val apostropheCandidate = Candidate(string = "don't", type = 1, length = 4, score = 100)
        assertEquals(
            "don't",
            EnglishSpaceHelper.resolveAutoCorrectText("dont", listOf(apostropheCandidate), enabled = true)
        )

        // Do not aggressively replace short valid words like "a" -> "apple".
        val completionCandidate = Candidate(string = "apple", type = 1, length = 1, score = 100)
        assertEquals(
            "a",
            EnglishSpaceHelper.resolveAutoCorrectText("a", listOf(completionCandidate), enabled = true)
        )
    }

    @Test
    fun shouldConvertDoubleSpaceToPeriodChecksWindowAndContext() {
        assertTrue(EnglishSpaceHelper.shouldConvertDoubleSpaceToPeriod("hello ", 250L, enabled = true))
        assertFalse(EnglishSpaceHelper.shouldConvertDoubleSpaceToPeriod("hello ", 900L, enabled = true))
        assertFalse(EnglishSpaceHelper.shouldConvertDoubleSpaceToPeriod("hello. ", 250L, enabled = true))
        assertFalse(EnglishSpaceHelper.shouldConvertDoubleSpaceToPeriod("hello  ", 250L, enabled = true))
        assertFalse(EnglishSpaceHelper.shouldConvertDoubleSpaceToPeriod("hello ", 250L, enabled = false))
    }
}
