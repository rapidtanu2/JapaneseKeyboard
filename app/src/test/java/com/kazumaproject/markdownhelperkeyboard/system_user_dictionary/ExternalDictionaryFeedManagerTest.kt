package com.kazumaproject.markdownhelperkeyboard.system_user_dictionary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream

class ExternalDictionaryFeedManagerTest {

    @Test
    fun decompressIfGzipHandlesBothGzipAndPlainText() {
        val tsv = "あぎー\tAGY\t固有名詞\nきぬた\t砧製作所\t名詞\n"
        val plain = tsv.toByteArray(Charsets.UTF_8)
        assertEquals(tsv, String(ExternalDictionaryFeedManager.decompressIfGzip(plain), Charsets.UTF_8))

        val baos = ByteArrayOutputStream()
        GZIPOutputStream(baos).use { it.write(plain) }
        val gz = baos.toByteArray()
        val decoded = String(ExternalDictionaryFeedManager.decompressIfGzip(gz), Charsets.UTF_8)
        assertEquals(tsv, decoded)

        val parsed = SystemUserDictionaryExternalParser.parse(ExternalDictionaryFeedManager.decompressIfGzip(gz))
        assertEquals(2, parsed.entries.size)
        assertEquals("あぎー", parsed.entries[0].yomi)
        assertEquals("AGY", parsed.entries[0].tango)
    }

    @Test
    fun defaultPresetFeedsPointToImeDictBuilderReleases() {
        val feeds = ExternalDictionaryFeedManager.defaultPresetFeeds()
        assertEquals(3, feeds.size)
        assertTrue(feeds.all { it.url.startsWith("https://github.com/rapidtanu2/ime-dict-builder/releases/latest/download/") })
        assertTrue(feeds.all { !it.enabled })
    }
}
