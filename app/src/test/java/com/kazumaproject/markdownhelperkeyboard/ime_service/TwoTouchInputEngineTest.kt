package com.kazumaproject.markdownhelperkeyboard.ime_service

import com.kazumaproject.core.domain.key.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TwoTouchInputEngineTest {

    @Test
    fun inputsHiraganaAndSymbolsInTwoTaps() {
        val engine = TwoTouchInputEngine()

        // か + い段(KeyKA) -> き
        val first = engine.handleKey(Key.KeyKA)
        assertTrue(first is TwoTouchInputEngine.Result.Pending)
        assertTrue(engine.isPending())

        val second = engine.handleKey(Key.KeyKA)
        assertEquals(TwoTouchInputEngine.Result.OutputChar('き'), second)
        assertFalse(engine.isPending())

        // た + え段(KeyTA) -> て
        engine.handleKey(Key.KeyTA)
        assertEquals(TwoTouchInputEngine.Result.OutputChar('て'), engine.handleKey(Key.KeyTA))

        // わ + ん(KeySA) -> ん
        engine.handleKey(Key.KeyWA)
        assertEquals(TwoTouchInputEngine.Result.OutputChar('ん'), engine.handleKey(Key.KeySA))

        // わ + ゛(KeyTA) -> DakutenToggle
        engine.handleKey(Key.KeyWA)
        assertEquals(TwoTouchInputEngine.Result.DakutenToggle, engine.handleKey(Key.KeyTA))
    }

    @Test
    fun clearCancelsPendingState() {
        val engine = TwoTouchInputEngine()
        engine.handleKey(Key.KeyA)
        assertTrue(engine.isPending())
        engine.clear()
        assertFalse(engine.isPending())
    }
}
