package com.sickrager.nativewebapp.helper

import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Hermetic tests for the deterministic profile naming scheme (refs #246).
 * The androidx ProfileStore itself requires a device WebView and is covered
 * by the beta device checklist instead.
 */
class WebViewProfileHelperTest {

    private fun webAppWithId(id: Int): WebApp = WebApp("", id)

    @Test
    fun profileNameContainsTheWebAppId() {
        assertEquals("webapp_1", WebViewProfileHelper.profileNameFor(webAppWithId(1)))
    }

    @Test
    fun profileNameIsStableAcrossInstances() {
        val webApp = webAppWithId(42)
        assertEquals(WebViewProfileHelper.profileNameFor(webApp), WebViewProfileHelper.profileNameFor(webApp))
    }

    @Test
    fun profileNamesDifferBetweenWebApps() {
        val first = WebViewProfileHelper.profileNameFor(webAppWithId(3))
        val second = WebViewProfileHelper.profileNameFor(webAppWithId(4))
        assertNotEquals(first, second)
    }

    @Test
    fun profileNamePrefixIsConstant() {
        assertEquals("webapp_", WebViewProfileHelper.PROFILE_NAME_PREFIX)
    }
}
