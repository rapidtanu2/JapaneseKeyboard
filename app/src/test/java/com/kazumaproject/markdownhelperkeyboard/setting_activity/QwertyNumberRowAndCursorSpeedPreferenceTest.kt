package com.kazumaproject.markdownhelperkeyboard.setting_activity

import android.app.Application
import android.content.Context
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import com.kazumaproject.markdownhelperkeyboard.R
import com.kazumaproject.markdownhelperkeyboard.ime_service.ImePreferencesSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class QwertyNumberRowAndCursorSpeedPreferenceTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        PreferenceManager.getDefaultSharedPreferences(context).edit().clear().commit()
        AppPreference.init(context)
    }

    @Test
    fun qwertyNumberRowDefaultsOnAndSnapshotReflectsChanges() {
        assertEquals(true, AppPreference.qwerty_show_number_buttons)
        assertTrue(ImePreferencesSnapshot.from(AppPreference).qwertyShowNumberButtonsPreference)

        AppPreference.qwerty_show_number_buttons = false
        assertEquals(false, AppPreference.qwerty_show_number_buttons)
        assertFalse(ImePreferencesSnapshot.from(AppPreference).qwertyShowNumberButtonsPreference)
    }

    @Test
    fun cursorLongPressRepeatDelayDefaultsAndClamps() {
        assertEquals(64, AppPreference.cursor_long_press_repeat_delay_ms_preference)
        assertEquals(64, ImePreferencesSnapshot.from(AppPreference).cursorLongPressRepeatDelayMs)

        AppPreference.cursor_long_press_repeat_delay_ms_preference = 5
        assertEquals(16, AppPreference.cursor_long_press_repeat_delay_ms_preference)

        AppPreference.cursor_long_press_repeat_delay_ms_preference = 500
        assertEquals(250, AppPreference.cursor_long_press_repeat_delay_ms_preference)

        AppPreference.cursor_long_press_repeat_delay_ms_preference = 32
        assertEquals(32, ImePreferencesSnapshot.from(AppPreference).cursorLongPressRepeatDelayMs)
    }

    @Test
    fun xmlDeclaresExpectedDefaults() {
        assertXmlPreference(R.xml.pref_qwerty, "qwerty_show_number_keys_buttons_preference", "SwitchPreferenceCompat", "true")
        assertXmlPreference(R.xml.pref_input_flick, "cursor_long_press_repeat_delay_ms_preference", "SeekBarPreference", "64")
    }

    private fun assertXmlPreference(xmlRes: Int, key: String, expectedTag: String, expectedDefault: String) {
        val parser = context.resources.getXml(xmlRes)
        parser.use {
            var matches = 0
            while (parser.eventType != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG &&
                    parser.getAttributeValue("http://schemas.android.com/apk/res/android", "key") == key
                ) {
                    matches++
                    assertEquals(expectedTag, parser.name)
                    assertEquals(
                        expectedDefault,
                        parser.getAttributeValue("http://schemas.android.com/apk/res/android", "defaultValue")
                    )
                }
                parser.next()
            }
            assertEquals(1, matches)
        }
    }
}
