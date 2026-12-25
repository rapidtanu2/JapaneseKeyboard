package com.kazumaproject.markdownhelperkeyboard.ime_service

/**
 * Simeji-style 3-state shift helper for the 12-key English mode when there is no composing text:
 * OFF (0) -> SHIFT_ON (1, next letter uppercase then back to OFF) -> CAPS_LOCK (2) -> OFF (0).
 */
object TenkeyEnglishShiftHelper {
    const val STATE_OFF = 0
    const val STATE_SHIFT_ON = 1
    const val STATE_CAPS_LOCK = 2

    fun nextState(current: Int): Int = when (current) {
        STATE_OFF -> STATE_SHIFT_ON
        STATE_SHIFT_ON -> STATE_CAPS_LOCK
        else -> STATE_OFF
    }

    fun applyShift(char: Char, currentState: Int): Pair<Char, Int> {
        if (!char.isLetter() || currentState == STATE_OFF) {
            return char to currentState
        }
        val upper = char.uppercaseChar()
        val next = if (currentState == STATE_SHIFT_ON) STATE_OFF else currentState
        return upper to next
    }
}
