package com.kazumaproject.data.emoticon

import org.junit.Assert.assertTrue
import org.junit.Test

class AsciiArtCatalogTest {

    @Test
    fun defaultEntriesContainMultilineAsciiArt() {
        assertTrue(AsciiArtCatalog.defaultEntries.isNotEmpty())
        assertTrue(AsciiArtCatalog.defaultEntries.all { it.contains('\n') })
    }
}
