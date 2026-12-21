package com.kazumaproject.markdownhelperkeyboard.converter.date

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.CANDIDATE_TYPE_DATE
import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * 「きょう」「あした」「いま」などの読み入力から現在日時・日付候補を動的生成するプロバイダ。
 */
object DynamicDateTimeCandidateProvider {

    private const val BASE_SCORE = 2000

    fun generate(
        reading: String,
        calendar: Calendar = Calendar.getInstance(),
        locale: Locale = Locale.JAPAN,
    ): List<Candidate> {
        if (reading.isEmpty()) return emptyList()
        val len = reading.length.coerceAtMost(UByte.MAX_VALUE.toInt()).toUByte()

        val strings: List<String> = when (reading) {
            "きょう", "ほんじつ" -> formatDates(offsetDays(calendar, 0), locale)
            "あした", "あす", "みょうにち" -> formatDates(offsetDays(calendar, 1), locale)
            "きのう", "さくじつ" -> formatDates(offsetDays(calendar, -1), locale)
            "あさって", "みょうごにち" -> formatDates(offsetDays(calendar, 2), locale)
            "おととい", "いっさくじつ" -> formatDates(offsetDays(calendar, -2), locale)
            "いま", "じこく" -> formatTimes(calendar, locale)
            "ことし" -> formatYears(offsetYears(calendar, 0))
            "らいねん" -> formatYears(offsetYears(calendar, 1))
            "きょねん", "さくねん" -> formatYears(offsetYears(calendar, -1))
            else -> return emptyList()
        }

        return strings.mapIndexed { index, text ->
            Candidate(
                string = text,
                type = CANDIDATE_TYPE_DATE,
                length = len,
                score = BASE_SCORE + index,
                yomi = reading,
            )
        }
    }

    private fun offsetDays(base: Calendar, days: Int): Calendar =
        (base.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, days) }

    private fun offsetYears(base: Calendar, years: Int): Calendar =
        (base.clone() as Calendar).apply { add(Calendar.YEAR, years) }

    private fun formatDates(cal: Calendar, locale: Locale): List<String> {
        val time = cal.time
        val ymdSlash = SimpleDateFormat("yyyy/MM/dd", locale).format(time)
        val mdSlash = SimpleDateFormat("M/d", locale).format(time)
        val ymdKanji = SimpleDateFormat("yyyy年M月d日", locale).format(time)
        val mdWeek = SimpleDateFormat("M月d日(E)", locale).format(time)
        val iso = SimpleDateFormat("yyyy-MM-dd", locale).format(time)
        val reiwa = formatReiwaDate(cal)
        return listOfNotNull(ymdSlash, mdSlash, ymdKanji, mdWeek, reiwa, iso).distinct()
    }

    private fun formatTimes(cal: Calendar, locale: Locale): List<String> {
        val time = cal.time
        val hmColon = SimpleDateFormat("HH:mm", locale).format(time)
        val hmKanji = SimpleDateFormat("H時m分", locale).format(time)
        val hmsColon = SimpleDateFormat("HH:mm:ss", locale).format(time)
        return listOf(hmColon, hmKanji, hmsColon).distinct()
    }

    private fun formatYears(cal: Calendar): List<String> {
        val year = cal.get(Calendar.YEAR)
        val reiwaYear = year - 2018
        val reiwa = when {
            reiwaYear == 1 -> "令和元年"
            reiwaYear > 1 -> "令和${reiwaYear}年"
            else -> null
        }
        return listOfNotNull("${year}年", reiwa)
    }

    private fun formatReiwaDate(cal: Calendar): String? {
        val reiwaYear = cal.get(Calendar.YEAR) - 2018
        if (reiwaYear < 1) return null
        val yearLabel = if (reiwaYear == 1) "元" else reiwaYear.toString()
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "令和${yearLabel}年${month}月${day}日"
    }
}
