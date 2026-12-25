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
            assertEquals(SymbolCategory.Hankaku, str.toSymbolCategory())
        }
        assertTrue(HankakuSymbolCatalog.defaultSymbols.containsAll(listOf("¥", "｡", "｢", "｣", "､", "･", "ｰ", "ﾞ", "ﾟ")))
    }
}
