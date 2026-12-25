package com.kazumaproject.markdownhelperkeyboard.ime_service

import com.kazumaproject.markdownhelperkeyboard.converter.candidate.Candidate

/**
 * Pure helper for English QWERTY space-key autocorrect and double-space-to-period shortcut.
 */
object EnglishSpaceHelper {

    private const val TYPO_CORRECTION_CANDIDATE_TYPE: Byte = 35
    const val DOUBLE_SPACE_PERIOD_WINDOW_MS: Long = 600L

    fun resolveAutoCorrectText(
        insertString: String,
        candidates: List<Candidate>,
        enabled: Boolean
    ): String {
        if (!enabled || insertString.isBlank() || candidates.isEmpty()) return insertString
        val top = candidates.firstOrNull() ?: return insertString
        val candidateText = top.string
        if (candidateText.isBlank() || candidateText == insertString) return insertString
        if (!candidateText.all { it.isLetter() || it == '\'' || it == '-' }) return insertString

        // Apply autocorrect for explicit typo-correction candidates (type 35),
        // case-only fixes, or tight apostrophe/prefix corrections (e.g., "dont" -> "don't").
        if (top.type == TYPO_CORRECTION_CANDIDATE_TYPE) return candidateText
        if (candidateText.equals(insertString, ignoreCase = true)) return candidateText
        val strippedCandidate = candidateText.replace("'", "")
        if (insertString.length >= 2 && strippedCandidate.equals(insertString, ignoreCase = true)) {
            return candidateText
        }
        return insertString
    }

    fun shouldConvertDoubleSpaceToPeriod(
        textBeforeCursor: String,
        elapsedMs: Long,
        enabled: Boolean,
        maxIntervalMs: Long = DOUBLE_SPACE_PERIOD_WINDOW_MS
    ): Boolean {
        if (!enabled) return false
        if (elapsedMs !in 1L..maxIntervalMs) return false
        if (textBeforeCursor.length < 2) return false
        if (textBeforeCursor.last() != ' ') return false
        val charBeforeSpace = textBeforeCursor[textBeforeCursor.length - 2]
        if (charBeforeSpace.isWhitespace()) return false
        return charBeforeSpace !in setOf('.', ',', '!', '?', ':', ';')
    }
}
