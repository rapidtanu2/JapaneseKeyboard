package com.kazumaproject.markdownhelperkeyboard.ime_service

import org.junit.Assert.assertEquals
import org.junit.Test

class TenkeyEnglishShiftHelperTest {

    @Test
    fun cyclesShiftStatesAndAppliesUppercase() {
        assertEquals(TenkeyEnglishShiftHelper.STATE_SHIFT_ON, TenkeyEnglishShiftHelper.nextState(TenkeyEnglishShiftHelper.STATE_OFF))
        assertEquals(TenkeyEnglishShiftHelper.STATE_CAPS_LOCK, TenkeyEnglishShiftHelper.nextState(TenkeyEnglishShiftHelper.STATE_SHIFT_ON))
        assertEquals(TenkeyEnglishShiftHelper.STATE_OFF, TenkeyEnglishShiftHelper.nextState(TenkeyEnglishShiftHelper.STATE_CAPS_LOCK))

        // Single shift turns back to OFF after one letter
        val (ch1, st1) = TenkeyEnglishShiftHelper.applyShift('a', TenkeyEnglishShiftHelper.STATE_SHIFT_ON)
        assertEquals('A', ch1)
        assertEquals(TenkeyEnglishShiftHelper.STATE_OFF, st1)

        // CapsLock stays ON across letters
        val (ch2, st2) = TenkeyEnglishShiftHelper.applyShift('b', TenkeyEnglishShiftHelper.STATE_CAPS_LOCK)
        assertEquals('B', ch2)
        assertEquals(TenkeyEnglishShiftHelper.STATE_CAPS_LOCK, st2)

        // Non-letters do not consume SHIFT_ON
        val (sym, st3) = TenkeyEnglishShiftHelper.applyShift('@', TenkeyEnglishShiftHelper.STATE_SHIFT_ON)
        assertEquals('@', sym)
        assertEquals(TenkeyEnglishShiftHelper.STATE_SHIFT_ON, st3)
    }
}
