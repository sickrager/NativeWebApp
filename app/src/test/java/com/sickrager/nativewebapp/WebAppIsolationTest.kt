package com.sickrager.nativewebapp

import com.google.gson.GsonBuilder
import com.sickrager.nativewebapp.backup.BackupCodec
import com.sickrager.nativewebapp.backup.BackupContent
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.model.deserializer.WebAppDeserializer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Hermetic persistence and copy tests for per-app profile isolation (refs #372). */
@RunWith(RobolectricTestRunner::class)
class WebAppIsolationTest {

    private fun deserialize(json: String): WebApp {
        val gson = GsonBuilder()
            .registerTypeAdapter(WebApp::class.java, WebAppDeserializer())
            .create()
        return gson.fromJson(json, WebApp::class.java)
    }

    @Test
    fun missingIsolationFlagDefaultsToTrue() {
        val app = deserialize("""{"baseUrl":"https://example.org","ID":0}""")
        assertTrue(app.isUseIsolatedProfile)
    }

    @Test
    fun nullIsolationFlagDefaultsToTrue() {
        val app = deserialize("""{"baseUrl":"https://example.org","ID":0,"isUseIsolatedProfile":null}""")
        assertTrue(app.isUseIsolatedProfile)
    }

    @Test
    fun explicitFalseIsolationFlagIsPreserved() {
        val app = deserialize("""{"baseUrl":"https://example.org","ID":0,"isUseIsolatedProfile":false}""")
        assertFalse(app.isUseIsolatedProfile)
    }

    @Test
    fun explicitTrueIsolationFlagIsPreserved() {
        val app = deserialize("""{"baseUrl":"https://example.org","ID":0,"isUseIsolatedProfile":true}""")
        assertTrue(app.isUseIsolatedProfile)
    }

    @Test
    fun copyConstructorTransfersIsolationFlag() {
        val original = WebApp("https://example.org", 0)
        original.isUseIsolatedProfile = false
        val copy = WebApp(original)
        assertFalse(copy.isUseIsolatedProfile)
    }

    @Test
    fun copySettingsDoesNotOverwritePerAppIsolation() {
        val app = WebApp("https://example.org", 0)
        app.isUseIsolatedProfile = false
        val template = WebApp("https://template.example", Int.MAX_VALUE)
        template.isUseIsolatedProfile = true
        template.isAllowCookies = false

        app.copySettings(template)

        assertFalse(app.isUseIsolatedProfile)
        assertFalse(app.isAllowCookies)
    }

    @Test
    fun backupRoundTripPreservesDisabledIsolation() {
        val app = WebApp("https://backup-isolation.example", 0)
        app.isUseIsolatedProfile = false
        val content = BackupContent(BackupCodec.CURRENT_FORMAT, listOf(app), null)

        val restored = BackupCodec.fromJson(BackupCodec.toJson(content))

        assertFalse(restored.webApps[0].isUseIsolatedProfile)
    }

    @Test
    fun dataManagerRoundTripPreservesDisabledIsolation() {
        val data = DataManager.getInstance()
        val url = "https://isolation-persistence.example"
        val app = WebApp(url, data.incrementedID)
        app.isUseIsolatedProfile = false
        data.addWebsite(app)

        data.loadAppData()

        val restored = data.websites.first { it.baseUrl == url }
        assertFalse(restored.isUseIsolatedProfile)
    }
}
