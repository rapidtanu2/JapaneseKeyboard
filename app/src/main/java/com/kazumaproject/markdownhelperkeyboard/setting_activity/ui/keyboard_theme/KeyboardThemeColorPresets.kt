package com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.keyboard_theme

import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.StringRes
import androidx.core.graphics.toColorInt
import com.kazumaproject.markdownhelperkeyboard.R
import com.kazumaproject.markdownhelperkeyboard.setting_activity.AppPreference

/** One-tap color presets for quick keyboard theme customization. */
internal data class KeyboardThemeColorPreset(
    val id: String,
    @StringRes val titleRes: Int,
    @ColorInt val swatchColor: Int,
    @ColorInt val bgColor: Int,
    @ColorInt val keyColor: Int,
    @ColorInt val specialKeyColor: Int,
    @ColorInt val keyTextColor: Int,
    @ColorInt val specialKeyTextColor: Int,
    @ColorInt val shortcutIconColor: Int,
    val borderEnable: Boolean,
    @ColorInt val borderColor: Int,
    val borderWidth: Int = 1,
    val liquidGlass: Boolean = false,
    val liquidGlassBlur: Int = 220,
    val liquidGlassKeyAlpha: Int = 255,
)

internal object KeyboardThemeColorPresets {
    val all: List<KeyboardThemeColorPreset> = listOf(
        KeyboardThemeColorPreset(
            id = "light",
            titleRes = R.string.theme_preset_light,
            swatchColor = "#ECEFF1".toColorInt(),
            bgColor = "#ECEFF1".toColorInt(),
            keyColor = Color.WHITE,
            specialKeyColor = "#CFD8DC".toColorInt(),
            keyTextColor = "#1C1C1E".toColorInt(),
            specialKeyTextColor = "#1C1C1E".toColorInt(),
            shortcutIconColor = "#37474F".toColorInt(),
            borderEnable = false,
            borderColor = "#B0BEC5".toColorInt(),
        ),
        KeyboardThemeColorPreset(
            id = "dark",
            titleRes = R.string.theme_preset_dark,
            swatchColor = "#1C1E24".toColorInt(),
            bgColor = "#121316".toColorInt(),
            keyColor = "#2A2D35".toColorInt(),
            specialKeyColor = "#1E2026".toColorInt(),
            keyTextColor = "#F2F4F8".toColorInt(),
            specialKeyTextColor = "#CBD5E1".toColorInt(),
            shortcutIconColor = "#E2E8F0".toColorInt(),
            borderEnable = false,
            borderColor = "#3E4451".toColorInt(),
        ),
        KeyboardThemeColorPreset(
            id = "tanuki_blue",
            titleRes = R.string.theme_preset_tanuki_blue,
            swatchColor = "#1E3A8A".toColorInt(),
            bgColor = "#0F172A".toColorInt(),
            keyColor = "#1E293B".toColorInt(),
            specialKeyColor = "#334155".toColorInt(),
            keyTextColor = "#F8FAFC".toColorInt(),
            specialKeyTextColor = "#38BDF8".toColorInt(),
            shortcutIconColor = "#7DD3FC".toColorInt(),
            borderEnable = false,
            borderColor = "#38BDF8".toColorInt(),
        ),
        KeyboardThemeColorPreset(
            id = "mint",
            titleRes = R.string.theme_preset_mint,
            swatchColor = "#4DB6AC".toColorInt(),
            bgColor = "#E0F2F1".toColorInt(),
            keyColor = Color.WHITE,
            specialKeyColor = "#B2DFDB".toColorInt(),
            keyTextColor = "#004D40".toColorInt(),
            specialKeyTextColor = "#00695C".toColorInt(),
            shortcutIconColor = "#00695C".toColorInt(),
            borderEnable = false,
            borderColor = "#80CBC4".toColorInt(),
        ),
        KeyboardThemeColorPreset(
            id = "sakura",
            titleRes = R.string.theme_preset_sakura,
            swatchColor = "#F48FB1".toColorInt(),
            bgColor = "#FCE4EC".toColorInt(),
            keyColor = Color.WHITE,
            specialKeyColor = "#F8BBD0".toColorInt(),
            keyTextColor = "#4A1525".toColorInt(),
            specialKeyTextColor = "#880E4F".toColorInt(),
            shortcutIconColor = "#AD1457".toColorInt(),
            borderEnable = false,
            borderColor = "#F48FB1".toColorInt(),
        ),
        KeyboardThemeColorPreset(
            id = "glass_sakura",
            titleRes = R.string.theme_preset_glass_sakura,
            swatchColor = "#F8BBD0".toColorInt(),
            bgColor = "#F9DCE6".toColorInt(),
            keyColor = "#B8FFFFFF".toColorInt(),
            specialKeyColor = "#99F4C6D7".toColorInt(),
            keyTextColor = "#A84463".toColorInt(),
            specialKeyTextColor = "#8E2D4C".toColorInt(),
            shortcutIconColor = "#B5486A".toColorInt(),
            borderEnable = true,
            borderColor = "#DDFFFFFF".toColorInt(),
            borderWidth = 1,
            liquidGlass = true,
            liquidGlassBlur = 180,
            liquidGlassKeyAlpha = 185,
        ),
        KeyboardThemeColorPreset(
            id = "glass_ice",
            titleRes = R.string.theme_preset_glass_ice,
            swatchColor = "#B3E5FC".toColorInt(),
            bgColor = "#DCEEFB".toColorInt(),
            keyColor = "#B8FFFFFF".toColorInt(),
            specialKeyColor = "#99BFE0F7".toColorInt(),
            keyTextColor = "#2B5B84".toColorInt(),
            specialKeyTextColor = "#1D466A".toColorInt(),
            shortcutIconColor = "#2B5B84".toColorInt(),
            borderEnable = true,
            borderColor = "#DDFFFFFF".toColorInt(),
            borderWidth = 1,
            liquidGlass = true,
            liquidGlassBlur = 180,
            liquidGlassKeyAlpha = 185,
        ),
        KeyboardThemeColorPreset(
            id = "high_contrast",
            titleRes = R.string.theme_preset_high_contrast,
            swatchColor = "#FFD600".toColorInt(),
            bgColor = Color.BLACK,
            keyColor = "#1A1A1A".toColorInt(),
            specialKeyColor = "#262626".toColorInt(),
            keyTextColor = Color.WHITE,
            specialKeyTextColor = "#FFD600".toColorInt(),
            shortcutIconColor = "#FFD600".toColorInt(),
            borderEnable = true,
            borderColor = Color.WHITE,
        ),
    )

    fun apply(preset: KeyboardThemeColorPreset, appPreference: AppPreference) {
        appPreference.theme_mode = "custom"
        appPreference.custom_theme_bg_color = preset.bgColor
        appPreference.custom_theme_key_color = preset.keyColor
        appPreference.custom_theme_special_key_color = preset.specialKeyColor
        appPreference.custom_theme_key_text_color = preset.keyTextColor
        appPreference.custom_theme_special_key_text_color = preset.specialKeyTextColor
        appPreference.custom_theme_shortcut_icon_color = preset.shortcutIconColor
        appPreference.custom_theme_border_enable = preset.borderEnable
        appPreference.custom_theme_border_color = preset.borderColor
        appPreference.custom_theme_border_width = preset.borderWidth
        appPreference.liquid_glass_preference = preset.liquidGlass
        appPreference.liquid_glass_blur_radius = preset.liquidGlassBlur
        appPreference.liquid_glass_key_alpha = preset.liquidGlassKeyAlpha
        appPreference.custom_theme_candidate_text_color = preset.keyTextColor
        appPreference.custom_theme_candidate_item_bg_color = Color.TRANSPARENT
        appPreference.custom_theme_candidate_item_pressed_bg_color = preset.specialKeyColor
        appPreference.custom_theme_candidate_empty_popup_bg_color = preset.specialKeyColor
        appPreference.custom_theme_candidate_empty_popup_text_color = preset.specialKeyTextColor
    }

    fun matches(preset: KeyboardThemeColorPreset, appPreference: AppPreference): Boolean {
        return appPreference.custom_theme_bg_color == preset.bgColor &&
            appPreference.custom_theme_key_color == preset.keyColor &&
            appPreference.custom_theme_special_key_color == preset.specialKeyColor &&
            appPreference.custom_theme_key_text_color == preset.keyTextColor &&
            appPreference.custom_theme_special_key_text_color == preset.specialKeyTextColor &&
            appPreference.custom_theme_border_enable == preset.borderEnable &&
            appPreference.liquid_glass_preference == preset.liquidGlass
    }
}
