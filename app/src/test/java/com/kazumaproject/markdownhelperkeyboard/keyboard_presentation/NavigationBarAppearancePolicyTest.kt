package com.kazumaproject.markdownhelperkeyboard.keyboard_presentation

import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationBarAppearancePolicyTest {

    @Test
    fun calculatesLightAndDarkBackgroundsAccurately() {
        assertTrue(NavigationBarAppearancePolicy.isLightBackground(Color.WHITE))
        assertTrue(NavigationBarAppearancePolicy.isLightBackground(0xFFF5F5F5.toInt()))
        assertFalse(NavigationBarAppearancePolicy.isLightBackground(Color.BLACK))
        assertFalse(NavigationBarAppearancePolicy.isLightBackground(0xFF1E1E1E.toInt()))
    }

    @Test
    fun resolvesEffectiveColorFromThemeMode() {
        assertEquals(
            0xFF123456.toInt(),
            NavigationBarAppearancePolicy.resolveEffectiveBackgroundColor("custom", 0xFF123456.toInt(), isNightMode = true),
        )
        assertEquals(
            Color.BLACK,
            NavigationBarAppearancePolicy.resolveEffectiveBackgroundColor("default", null, isNightMode = true),
        )
        assertEquals(
            Color.WHITE,
            NavigationBarAppearancePolicy.resolveEffectiveBackgroundColor("light", null, isNightMode = true),
        )
    }
}
