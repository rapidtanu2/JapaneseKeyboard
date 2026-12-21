package com.kazumaproject.markdownhelperkeyboard.converter.date

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CANDIDATE_TYPE_DATE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class DynamicDateTimeCandidateProviderTest {

    private fun fixedCalendar(): Calendar = Calendar.getInstance(Locale.JAPAN).apply {
        set(2026, Calendar.DECEMBER, 21, 9, 25, 42)
        set(Calendar.MILLISECOND, 0)
    }

    @Test
    fun generatesDateCandidatesForTodayAndTomorrow() {
        val today = DynamicDateTimeCandidateProvider.generate("きょう", fixedCalendar(), Locale.JAPAN)
        assertTrue(today.isNotEmpty())
        assertTrue(today.all { it.type == CANDIDATE_TYPE_DATE })
        val texts = today.map { it.string }
        assertTrue("2026/12/21" in texts)
        assertTrue("12/21" in texts)
        assertTrue("2026年12月21日" in texts)
        assertTrue("令和8年12月21日" in texts)
        assertTrue("2026-12-21" in texts)

        val tomorrow = DynamicDateTimeCandidateProvider.generate("あした", fixedCalendar(), Locale.JAPAN)
        assertTrue("2026/12/22" in tomorrow.map { it.string })
    }

    @Test
    fun generatesTimeAndYearCandidates() {
        val now = DynamicDateTimeCandidateProvider.generate("いま", fixedCalendar(), Locale.JAPAN)
        val nowTexts = now.map { it.string }
        assertTrue("09:25" in nowTexts)
        assertTrue("9時25分" in nowTexts)
        assertTrue("09:25:42" in nowTexts)

        val year = DynamicDateTimeCandidateProvider.generate("ことし", fixedCalendar(), Locale.JAPAN)
        assertEquals(listOf("2026年", "令和8年"), year.map { it.string })
    }

    @Test
    fun returnsEmptyForUnrelatedReading() {
        assertTrue(DynamicDateTimeCandidateProvider.generate("ねこ", fixedCalendar(), Locale.JAPAN).isEmpty())
    }
}
