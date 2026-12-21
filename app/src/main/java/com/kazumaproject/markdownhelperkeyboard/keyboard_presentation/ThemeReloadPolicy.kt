package com.kazumaproject.markdownhelperkeyboard.keyboard_presentation

import com.kazumaproject.markdownhelperkeyboard.setting_activity.AppPreference

/**
 * キーボードの配色・テーマ設定の変更を検知し、再起動なしで UI 再構築を行うためのスナップショット。
 */
data class ThemeSignature(
    val themeMode: String?,
    val seedColor: Int?,
    val customBgColor: Int?,
    val customKeyColor: Int?,
    val customSpecialKeyColor: Int?,
    val customKeyTextColor: Int?,
    val customSpecialKeyTextColor: Int?,
    val customCandidateTextColor: Int?,
    val customCandidateItemBgColor: Int?,
    val customCandidateItemPressedBgColor: Int?,
    val customBorderEnable: Boolean?,
    val customBorderColor: Int?,
    val customBorderWidth: Int?,
    val customInputColorEnable: Boolean?,
    val preEditBgColor: Int?,
    val preEditTextColor: Int?,
    val postEditBgColor: Int?,
    val postEditTextColor: Int?,
    val shortcutIconColor: Int?,
    val skinId: String?,
    val liquidGlass: Boolean?,
    val bgImageUri: String?,
    val bgVideoUri: String?,
) {
    companion object {
        fun capture(appPreference: AppPreference): ThemeSignature = ThemeSignature(
            themeMode = appPreference.theme_mode,
            seedColor = appPreference.seedColor,
            customBgColor = appPreference.custom_theme_bg_color,
            customKeyColor = appPreference.custom_theme_key_color,
            customSpecialKeyColor = appPreference.custom_theme_special_key_color,
            customKeyTextColor = appPreference.custom_theme_key_text_color,
            customSpecialKeyTextColor = appPreference.custom_theme_special_key_text_color,
            customCandidateTextColor = appPreference.custom_theme_candidate_text_color,
            customCandidateItemBgColor = appPreference.custom_theme_candidate_item_bg_color,
            customCandidateItemPressedBgColor = appPreference.custom_theme_candidate_item_pressed_bg_color,
            customBorderEnable = appPreference.custom_theme_border_enable,
            customBorderColor = appPreference.custom_theme_border_color,
            customBorderWidth = appPreference.custom_theme_border_width,
            customInputColorEnable = appPreference.custom_theme_input_color_enable,
            preEditBgColor = appPreference.custom_theme_pre_edit_bg_color,
            preEditTextColor = appPreference.custom_theme_pre_edit_text_color,
            postEditBgColor = appPreference.custom_theme_post_edit_bg_color,
            postEditTextColor = appPreference.custom_theme_post_edit_text_color,
            shortcutIconColor = appPreference.custom_theme_shortcut_icon_color,
            skinId = appPreference.keyboardSkin.name,
            liquidGlass = appPreference.liquid_glass_preference,
            bgImageUri = appPreference.keyboard_background_image_uri,
            bgVideoUri = appPreference.keyboard_background_video_uri,
        )

        fun needsRebuild(previous: ThemeSignature?, current: ThemeSignature): Boolean {
            return previous != null && previous != current
        }
    }
}
