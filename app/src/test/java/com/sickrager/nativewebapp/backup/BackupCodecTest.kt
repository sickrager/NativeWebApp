package com.sickrager.nativewebapp.backup

import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic roundtrip tests for the plaintext payload of the encrypted full
 * backup (refs #273): serialization must preserve all web app fields, the
 * per-app adblock settings and the global settings.
 */
class BackupCodecTest {

    private fun webApp(url: String, id: Int, title: String): WebApp {
        val app = WebApp(url, id)
        app.title = title
        app.isAllowCookies = false
        app.isUseAdblock = true
        app.userAgent = "TestUA/1.0"
        app.isUseCustomUserAgent = true
        app.order = id
        app.adBlockSettings = mutableListOf(AdblockConfig("EasyList", "https://example.org/easylist.txt"))
        return app
    }

    @Test
    fun roundTripPreservesWebAppFields() {
        val content = BackupContent(
            BackupCodec.CURRENT_FORMAT,
            listOf(webApp("https://example.org", 0, "Example"), webApp("https://second.org", 1, "Second")),
            GlobalSettings()
        )
        val restored = BackupCodec.fromJson(BackupCodec.toJson(content))
        assertEquals(2, restored.webApps.size)
        val first = restored.webApps[0]
        assertEquals("https://example.org", first.baseUrl)
        assertEquals("Example", first.title)
        assertEquals(false, first.isAllowCookies)
        assertEquals(true, first.isUseAdblock)
        assertEquals("TestUA/1.0", first.userAgent)
        assertEquals(true, first.isUseCustomUserAgent)
        assertEquals(0, first.order)
        assertEquals(1, first.adBlockSettings.size)
        assertEquals("EasyList", first.adBlockSettings[0].label)
        assertEquals("https://example.org/easylist.txt", first.adBlockSettings[0].value)
        assertEquals("Second", restored.webApps[1].title)
    }

    @Test
    fun roundTripPreservesGlobalSettings() {
        val settings = GlobalSettings()
        settings.themeId = 2
        settings.sortingMode = 1
        settings.isTwoFingerMultitouch = false
        val content = BackupContent(BackupCodec.CURRENT_FORMAT, emptyList(), settings)
        val restored = BackupCodec.fromJson(BackupCodec.toJson(content))
        assertNotNull(restored.globalSettings)
        assertEquals(2, restored.globalSettings!!.themeId)
        assertEquals(1, restored.globalSettings!!.sortingMode)
        assertEquals(false, restored.globalSettings!!.isTwoFingerMultitouch)
        assertEquals(true, restored.webApps.isEmpty())
    }

    @Test
    fun missingAdblockSettingsDeserializeToEmptyList() {
        // Backups written before the adblock field existed must still load.
        val json = "{\"format\":1,\"webApps\":[{\"baseUrl\":\"https://example.org\",\"ID\":0,\"adBlockSettings\":null}],\"globalSettings\":null}"
        val restored = BackupCodec.fromJson(json)
        assertEquals(1, restored.webApps.size)
        assertTrue(restored.webApps[0].adBlockSettings.isEmpty())
    }

    @Test
    fun encryptedRoundTripOverCodecPayload() {
        val content = BackupContent(BackupCodec.CURRENT_FORMAT, listOf(webApp("https://example.org", 0, "Example")), null)
        val payload = BackupCodec.toJson(content).toByteArray(Charsets.UTF_8)
        val password = "backup password".toCharArray()
        val encrypted = BackupCrypto.encrypt(payload, password)
        val decrypted = BackupCodec.fromJson(String(BackupCrypto.decrypt(encrypted, password), Charsets.UTF_8))
        assertEquals("Example", decrypted.webApps[0].title)
    }
}
