package com.kazumaproject.domain

import com.kazumaproject.data.symbol.SymbolCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HankakuSymbolCatalogTest {

    @Test
    fun catalogCoversAllStandardAsciiSymbolsAndMapsToHankaku() {
        val asciiSymbols = "!\"#\$%&'()*+,-./:;<=>?@[\\]^_`{|}~"
        asciiSymbols.forEach { ch ->
            val str = ch.toString()
            assertTrue("Missing ASCII symbol: $str", str in HankakuSymbolCatalog.defaultSymbols)
            assertTrue(
                "Unexpected category for $str: ${str.toSymbolCategory()}",
                str.toSymbolCategory() in setOf(
                    SymbolCategory.Hankaku,
                    SymbolCategory.PUNCTUATION_AND_DIACRITICS,
                    SymbolCategory.BRACKETS_AND_QUOTES,
                    SymbolCategory.MATH_AND_UNITS
                )
            )
        }
        assertTrue(HankakuSymbolCatalog.defaultSymbols.containsAll(listOf("¥", "｡", "｢", "｣", "､", "･", "ｰ", "ﾞ", "ﾟ")))
    }
}
