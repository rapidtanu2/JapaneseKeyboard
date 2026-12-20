package com.kazumaproject.markdownhelperkeyboard.user_dictionary

import com.kazumaproject.markdownhelperkeyboard.user_dictionary.database.UserWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserDictionaryMarkdownCodecTest {

    @Test
    fun roundTripPreservesWordsAndEscapedPipes() {
        val original = listOf(
            UserWord(id = 1, word = "AGY", reading = "あぎー", posIndex = 0, posScore = 4000),
            UserWord(id = 2, word = "a|b", reading = "えーぱいぷびー", posIndex = 9, posScore = 4000),
            UserWord(id = 3, word = "走る", reading = "はしる", posIndex = 1, posScore = 4000),
        )

        val md = UserDictionaryMarkdownCodec.toMarkdown(original)
        val parsed = UserDictionaryMarkdownCodec.parseMarkdown(md)

        assertEquals(3, parsed.size)
        val byReading = parsed.associateBy { it.reading }
        assertEquals("AGY", byReading["あぎー"]?.word)
        assertEquals(0, byReading["あぎー"]?.posIndex)
        assertEquals("a|b", byReading["えーぱいぷびー"]?.word)
        assertEquals(9, byReading["えーぱいぷびー"]?.posIndex)
        assertEquals("走る", byReading["はしる"]?.word)
        assertEquals(1, byReading["はしる"]?.posIndex)
    }

    @Test
    fun parseMarkdownSupportsDictionaryMdPosNames() {
        val md = """
            # 日本語変換辞書マスター

            | 読み | 単語 | 品詞 | メモ |
            | :--- | :--- | :--- | :--- |
            | あぎー | AGY | 固有名詞 | エージェント |
            | きぬた | 砧製作所 | 組織名 | 個人事業主屋号 |
            | じゅうしょ | 大阪府大阪市東淀川区東中島2-13-16 | 名詞 |  |
        """.trimIndent()

        val parsed = UserDictionaryMarkdownCodec.parseMarkdown(md)
        assertEquals(3, parsed.size)
        assertTrue(parsed.all { it.posIndex == 0 })
    }

    @Test
    fun mergeUnionAddsMissingRemoteWordsWithoutDroppingLocal() {
        val local = listOf(
            UserWord(id = 1, word = "AGY", reading = "あぎー", posIndex = 0, posScore = 4000),
        )
        val remote = listOf(
            UserWord(id = 0, word = "AGY", reading = "あぎー", posIndex = 0, posScore = 4000),
            UserWord(id = 0, word = "砧製作所", reading = "きぬた", posIndex = 0, posScore = 4000),
        )

        val merged = UserDictionaryMarkdownCodec.mergeUnion(local, remote)
        assertEquals(2, merged.size)
        assertTrue(merged.any { it.word == "砧製作所" })
    }
}
