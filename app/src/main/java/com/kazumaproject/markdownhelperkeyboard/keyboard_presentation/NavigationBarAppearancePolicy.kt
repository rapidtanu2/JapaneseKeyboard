package com.kazumaproject.markdownhelperkeyboard.keyboard_presentation

import android.graphics.Color
import androidx.core.graphics.ColorUtils

/**
 * キーボード背景色の輝度に応じて、システムナビゲーションバー（収納矢印・IME切替アイコン）の
 * 明暗コントラストを決定するポリシー。
 */
object NavigationBarAppearancePolicy {

    /**
     * 背景色が明るい場合は true（アイコンを暗色にする）、暗い場合は false（アイコンを白にする）。
     */
    fun isLightBackground(color: Int): Boolean {
        val opaque = ColorUtils.setAlphaComponent(color, 255)
        return ColorUtils.calculateLuminance(opaque) > 0.5
    }

    fun resolveEffectiveBackgroundColor(
        themeMode: String?,
        customBgColor: Int?,
        isNightMode: Boolean,
    ): Int = when (themeMode) {
        "custom" -> customBgColor ?: Color.WHITE
        "light" -> Color.WHITE
        "dark" -> Color.BLACK
        else -> if (isNightMode) Color.BLACK else Color.WHITE
    }
}
