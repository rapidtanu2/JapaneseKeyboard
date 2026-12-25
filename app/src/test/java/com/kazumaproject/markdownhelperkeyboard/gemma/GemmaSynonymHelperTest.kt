package com.kazumaproject.markdownhelperkeyboard.gemma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GemmaSynonymHelperTest {

    @Test
    fun parseSynonymsCleansBulletsNumbersDuplicatesAndOriginal() {
        val raw = """
            1. 迅速
            2) スピーディー
            ・素早い
            - 手早い
            ・迅速
            ・速い
        """.trimIndent()

        val parsed = GemmaSynonymHelper.parseSynonyms(raw, "速い")
        assertEquals(listOf("迅速", "スピーディー", "素早い", "手早い"), parsed)
    }

    @Test
    fun buildPromptIncludesSourceText() {
        val prompt = GemmaSynonymHelper.buildPrompt("嬉しい")
        assertTrue(prompt.contains("嬉しい"))
    }
}
