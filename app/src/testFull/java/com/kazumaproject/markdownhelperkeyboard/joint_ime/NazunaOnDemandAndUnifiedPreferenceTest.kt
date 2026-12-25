package com.kazumaproject.markdownhelperkeyboard.joint_ime

import android.app.Application
import android.content.Context
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import com.kazumaproject.markdownhelperkeyboard.BuildConfig
import com.kazumaproject.markdownhelperkeyboard.ime_service.ImePreferencesSnapshot
import com.kazumaproject.markdownhelperkeyboard.setting_activity.AppPreference
import com.kazumaproject.markdownhelperkeyboard.variant.AppVariantConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class NazunaOnDemandAndUnifiedPreferenceTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        PreferenceManager.getDefaultSharedPreferences(context).edit().clear().commit()
        AppPreference.init(context)
    }

    @Test
    fun unifiedBinaryExposesAiCapabilitiesAndMasterSwitch() {
        assertTrue(AppVariantConfig.hasZenz)
        assertTrue(AppVariantConfig.hasGemma)
        assertEquals(BuildConfig.AI_ENABLED_BY_DEFAULT, AppPreference.ai_features_master_enabled_preference)

        AppPreference.ai_features_master_enabled_preference = false
        val snapshot = ImePreferencesSnapshot.from(AppPreference)
        assertFalse(snapshot.zenzEnableStatePreference)
        assertFalse(snapshot.zenzEnableLongPressConversionPreference)
        assertFalse(snapshot.zenzRerankPreference)
        assertFalse(snapshot.zenzaiDraftPreference)
    }

    @Test
    fun nazunaDefaultModelMetadataIsConfiguredForOnDemandDownload() {
        assertTrue(CandidateRerankerProvider.isSupported)
        assertTrue(CandidateRerankerProvider.DEFAULT_MODEL_URL.startsWith("https://"))
        assertEquals(64, CandidateRerankerProvider.DEFAULT_MODEL_SHA256.length)
    }
}
