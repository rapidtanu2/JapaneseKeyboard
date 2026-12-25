package com.kazumaproject.markdownhelperkeyboard.ime_service

import com.kazumaproject.core.domain.delete.SwipeDeleteStepCalculator

/**
 * Pure helper for calculating swipe-delete step counts and word/clause selection lengths
 * when dragging left from the delete key (and shrinking/canceling when dragging back right).
 */
object DeleteSwipeWordSelector {

    fun calculateSwipeSteps(
        deltaX: Float,
        activationThresholdPx: Float,
        stepPx: Float,
        currentlyActive: Boolean
    ): Int = SwipeDeleteStepCalculator.calculateSteps(
        deltaX = deltaX,
        activationThresholdPx = activationThresholdPx,
        stepPx = stepPx,
        currentlyActive = currentlyActive
    )

    fun computeSelectionLength(
        textBeforeCursor: String,
        wordCount: Int,
        boundaryChars: Set<Char>
    ): Int {
        if (wordCount <= 0 || textBeforeCursor.isEmpty()) return 0
        var index = textBeforeCursor.length
        var remainingWords = wordCount

        while (remainingWords > 0 && index > 0) {
            // Skip trailing whitespace as part of the token being selected.
            while (index > 0 && textBeforeCursor[index - 1].isWhitespace()) {
                index--
            }
            if (index <= 0) break

            val lastChar = textBeforeCursor[index - 1]
            if (lastChar in boundaryChars) {
                index--
                remainingWords--
                continue
            }

            val group = charGroup(lastChar)
            while (index > 0) {
                val c = textBeforeCursor[index - 1]
                if (c.isWhitespace() || c in boundaryChars || charGroup(c) != group) {
                    break
                }
                index--
            }
            remainingWords--
        }

        return textBeforeCursor.length - index
    }

    private enum class CharGroup {
        HIRAGANA,
        KATAKANA,
        KANJI,
        ALPHANUMERIC,
        OTHER
    }

    private fun charGroup(c: Char): CharGroup = when {
        c in '\u3040'..'\u309F' || c == 'ー' -> CharGroup.HIRAGANA
        c in '\u30A0'..'\u30FF' -> CharGroup.KATAKANA
        c in '\u4E00'..'\u9FFF' || c in '\u3400'..'\u4DBF' -> CharGroup.KANJI
        c.isLetterOrDigit() || c == '\'' || c == '_' -> CharGroup.ALPHANUMERIC
        else -> CharGroup.OTHER
    }
}
