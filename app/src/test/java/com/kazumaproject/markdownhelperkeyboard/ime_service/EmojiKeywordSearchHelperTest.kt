package com.kazumaproject.markdownhelperkeyboard.ime_service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiKeywordSearchHelperTest {

    @Test
    fun expandQueriesNormalizesKatakanaAndEnglishAliases() {
        val nekoQueries = EmojiKeywordSearchHelper.expandQueries("ネコ")
        assertTrue(nekoQueries.contains("ネコ"))
        assertTrue(nekoQueries.contains("ねこ"))

        val catQueries = EmojiKeywordSearchHelper.expandQueries("Cat")
        assertTrue(catQueries.contains("ねこ"))

        assertEquals(emptyList<String>(), EmojiKeywordSearchHelper.expandQueries("   "))
    }
}
