package com.kazumaproject.markdownhelperkeyboard.ime_service

import com.kazumaproject.core.domain.key.Key

/**
 * Stateful 2-touch (pager / Pokébell-style) Japanese input engine for the 12-key layout.
 * First tap selects the row (あ行〜わ行 / 記号), second tap selects the column (あ段〜お段).
 */
class TwoTouchInputEngine {

    sealed interface Result {
        data class Pending(val rowKey: Key, val previewHint: String) : Result
        data class OutputChar(val char: Char) : Result
        data object DakutenToggle : Result
        data object HandakutenToggle : Result
        data object Unhandled : Result
    }

    private var pendingRowKey: Key? = null

    fun isPending(): Boolean = pendingRowKey != null

    fun clear() {
        pendingRowKey = null
    }

    fun handleKey(key: Key): Result {
        val currentRow = pendingRowKey
        if (currentRow == null) {
            val hint = ROW_HINTS[key] ?: return Result.Unhandled
            pendingRowKey = key
            return Result.Pending(key, hint)
        }

        val colIndex = COLUMN_INDEX[key]
        if (colIndex == null) {
            pendingRowKey = null
            return Result.Unhandled
        }

        pendingRowKey = null
        if (currentRow == Key.KeyWA) {
            return when (colIndex) {
                0 -> Result.OutputChar('わ')
                1 -> Result.OutputChar('を')
                2 -> Result.OutputChar('ん')
                3 -> Result.DakutenToggle
                4 -> Result.HandakutenToggle
                5 -> Result.OutputChar('ー')
                6 -> Result.OutputChar('、')
                7 -> Result.OutputChar('。')
                8 -> Result.OutputChar('！')
                9 -> Result.OutputChar('？')
                else -> Result.OutputChar('・')
            }
        }

        val rowChars = ROW_CHARS[currentRow] ?: return Result.Unhandled
        val ch = rowChars.getOrNull(colIndex) ?: return Result.Unhandled
        return Result.OutputChar(ch)
    }

    companion object {
        private val ROW_HINTS: Map<Key, String> = mapOf(
            Key.KeyA to "[あ]",
            Key.KeyKA to "[か]",
            Key.KeySA to "[さ]",
            Key.KeyTA to "[た]",
            Key.KeyNA to "[な]",
            Key.KeyHA to "[は]",
            Key.KeyMA to "[ま]",
            Key.KeyYA to "[や]",
            Key.KeyRA to "[ら]",
            Key.KeyWA to "[わ]",
            Key.KeyKutouten to "[記]"
        )

        private val COLUMN_INDEX: Map<Key, Int> = mapOf(
            Key.KeyA to 0,
            Key.KeyKA to 1,
            Key.KeySA to 2,
            Key.KeyTA to 3,
            Key.KeyNA to 4,
            Key.KeyHA to 5,
            Key.KeyMA to 6,
            Key.KeyYA to 7,
            Key.KeyRA to 8,
            Key.KeyWA to 9,
            Key.KeyKutouten to 10
        )

        private val ROW_CHARS: Map<Key, List<Char>> = mapOf(
            Key.KeyA to listOf('あ', 'い', 'う', 'え', 'お'),
            Key.KeyKA to listOf('か', 'き', 'く', 'け', 'こ'),
            Key.KeySA to listOf('さ', 'し', 'す', 'せ', 'そ'),
            Key.KeyTA to listOf('た', 'ち', 'つ', 'て', 'と'),
            Key.KeyNA to listOf('な', 'に', 'ぬ', 'ね', 'の'),
            Key.KeyHA to listOf('は', 'ひ', 'ふ', 'へ', 'ほ'),
            Key.KeyMA to listOf('ま', 'み', 'む', 'め', 'も'),
            Key.KeyYA to listOf('や', '（', 'ゆ', '）', 'よ'),
            Key.KeyRA to listOf('ら', 'り', 'る', 'れ', 'ろ'),
            Key.KeyKutouten to listOf('、', '。', '？', '！', '・', 'ー', '「', '」', '（', '）')
        )
    }
}
