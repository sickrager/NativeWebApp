package com.sickrager.nativewebapp

import com.google.gson.GsonBuilder
import com.sickrager.nativewebapp.backup.BackupCodec
import com.sickrager.nativewebapp.backup.BackupContent
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.model.deserializer.GlobalSettingsDeserializer
import com.sickrager.nativewebapp.model.deserializer.WebAppDeserializer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Hermetic tests for the global isolation default applied to new web apps (refs #377). */
@RunWith(RobolectricTestRunner::class)
class GlobalSandboxDefaultTest {

    private fun deserializeGlobalSettings(json: String): GlobalSettings {
        val gson = GsonBuilder()
            .registerTypeAdapter(WebApp::class.java, WebAppDeserializer())
            .registerTypeAdapter(GlobalSettings::class.java, GlobalSettingsDeserializer())
            .create()
        return gson.fromJson(json, GlobalSettings::class.java)
    }

    @Test
    fun newWebAppAppliesEnabledGlobalDefault() {
        val app = WebApp("https://new-default-enabled.example", 0)
        app.isUseIsolatedProfile = false

        app.applySettingsForNewWebApp(true)

        assertTrue(app.isUseIsolatedProfile)
        assertFalse(app.isOverrideGlobalSettings)
    }

    @Test
    fun newWebAppAppliesDisabledGlobalDefault() {
        val app = WebApp("https://new-default-disabled.example", 0)

        app.applySettingsForNewWebApp(false)

        assertFalse(app.isUseIsolatedProfile)
        assertFalse(app.isOverrideGlobalSettings)
    }

    @Test
    fun disabledGlobalDefaultDoesNotOverwriteExistingApp() {
        val app = WebApp("https://existing-enabled.example", 0)
        val template = WebApp("about:blank", Int.MAX_VALUE)
        template.isUseIsolatedProfile = false

        app.copySettings(template)

        assertTrue(app.isUseIsolatedProfile)
    }

    @Test
    fun missingGlobalDefaultFlagDefaultsToTrue() {
        val settings = deserializeGlobalSettings(
            """{"globalWebApp":{"baseUrl":"about:blank","ID":2147483647}}"""
        )

        assertTrue(settings.globalWebApp.isUseIsolatedProfile)
    }

    @Test
    fun explicitDisabledGlobalDefaultIsPreserved() {
        val settings = deserializeGlobalSettings(
            """{"globalWebApp":{"baseUrl":"about:blank","ID":2147483647,"isUseIsolatedProfile":false}}"""
        )

        assertFalse(settings.globalWebApp.isUseIsolatedProfile)
    }

    @Test
    fun backupRoundTripPreservesDisabledGlobalDefault() {
        val globalSettings = GlobalSettings()
        globalSettings.globalWebApp.isUseIsolatedProfile = false
        val content = BackupContent(BackupCodec.CURRENT_FORMAT, emptyList(), globalSettings)

        val restored = BackupCodec.fromJson(BackupCodec.toJson(content))

        val restoredSettings = requireNotNull(restored.globalSettings)
        assertFalse(restoredSettings.globalWebApp.isUseIsolatedProfile)
    }

    @Test
    fun dataManagerRoundTripPreservesDisabledGlobalDefault() {
        val data = DataManager.getInstance()
        val previousDefault = data.settings.globalWebApp.isUseIsolatedProfile
        try {
            data.settings.globalWebApp.isUseIsolatedProfile = false
            data.saveGlobalSettings()

            data.loadAppData()

            assertFalse(data.settings.globalWebApp.isUseIsolatedProfile)
        } finally {
            data.settings.globalWebApp.isUseIsolatedProfile = previousDefault
            data.saveGlobalSettings()
        }
    }
}
