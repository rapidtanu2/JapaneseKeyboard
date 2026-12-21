package com.kazumaproject.markdownhelperkeyboard.keyboard_presentation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeReloadPolicyTest {

    private fun baseSignature(): ThemeSignature = ThemeSignature(
        themeMode = "default",
        seedColor = 0,
        customBgColor = -1,
        customKeyColor = -2,
        customSpecialKeyColor = -3,
        customKeyTextColor = -4,
        customSpecialKeyTextColor = -5,
        customCandidateTextColor = -6,
        customCandidateItemBgColor = -7,
        customCandidateItemPressedBgColor = -8,
        customBorderEnable = false,
        customBorderColor = -9,
        customBorderWidth = 1,
        customInputColorEnable = false,
        preEditBgColor = -10,
        preEditTextColor = -11,
        postEditBgColor = -12,
        postEditTextColor = -13,
        shortcutIconColor = -14,
        skinId = "DEFAULT",
        liquidGlass = false,
        bgImageUri = "",
        bgVideoUri = "",
    )

    @Test
    fun needsRebuildOnlyWhenPreviousExistsAndDiffers() {
        val base = baseSignature()
        assertFalse(ThemeSignature.needsRebuild(null, base))
        assertFalse(ThemeSignature.needsRebuild(base, base.copy()))
        assertTrue(ThemeSignature.needsRebuild(base, base.copy(themeMode = "custom")))
        assertTrue(ThemeSignature.needsRebuild(base, base.copy(seedColor = -19776)))
        assertTrue(ThemeSignature.needsRebuild(base, base.copy(customBgColor = 0x123456)))
    }
}
