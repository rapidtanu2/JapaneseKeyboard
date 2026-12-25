package com.kazumaproject.markdownhelperkeyboard.ime_service

/**
 * Helper for normalizing emoji keyword queries (supporting both Japanese hiragana/katakana
 * and common English emoji keywords).
 */
object EmojiKeywordSearchHelper {

    private val englishAliasToJapanese = mapOf(
        "cat" to listOf("ねこ", "猫"),
        "dog" to listOf("いぬ", "犬"),
        "smile" to listOf("わらい", "えがお", "にこ"),
        "laugh" to listOf("わらい", "ばくしょう"),
        "cry" to listOf("なき", "なみだ"),
        "love" to listOf("あい", "はーと"),
        "heart" to listOf("はーと", "ハート"),
        "star" to listOf("ほし", "きらきら"),
        "fire" to listOf("ひ", "ほのお"),
        "sun" to listOf("たいよう", "はれ"),
        "rain" to listOf("あめ"),
        "snow" to listOf("ゆき"),
        "food" to listOf("たべもの"),
        "coffee" to listOf("こーひー"),
        "beer" to listOf("びーる"),
        "music" to listOf("おんがく", "おんぷ"),
        "car" to listOf("くるま"),
        "ok" to listOf("おっけー", "ぐっど"),
        "good" to listOf("ぐっど", "いいね"),
        "thanks" to listOf("ありがとう", "おじぎ"),
        "sorry" to listOf("ごめん", "あやまる"),
        "party" to listOf("ぱーてぃー", "いわい"),
        "sleep" to listOf("ねる", "ねむい"),
        "angry" to listOf("おこる", "いかり"),
        "check" to listOf("ちぇっく")
    )

    fun expandQueries(rawQuery: String): List<String> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return emptyList()
        val result = linkedSetOf<String>()
        val hira = katakanaToHiragana(trimmed)
        result += trimmed
        result += hira
        val lower = trimmed.lowercase()
        englishAliasToJapanese[lower]?.forEach { result += it }
        return result.toList()
    }

    fun katakanaToHiragana(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            if (c in '\u30A1'..'\u30F6') {
                sb.append((c.code - 0x60).toChar())
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }
}
