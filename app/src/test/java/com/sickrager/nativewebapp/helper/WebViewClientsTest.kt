package com.sickrager.nativewebapp.helper

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the external-vs-internal host decision of
 * CustomBrowser (refs #268, step 3): the audit finding #113/4 substring
 * bug must stay fixed (equal or subdomain stays internal, everything else
 * including the attacker suffix opens externally). Pure JVM.
 */
class WebViewClientsTest {

    @Test
    fun equalHostStaysInternal() {
        assertTrue(CustomBrowser.staysOnBaseHost("example.com", "example.com"))
    }

    @Test
    fun subdomainStaysInternal() {
        assertTrue(CustomBrowser.staysOnBaseHost("app.example.com", "example.com"))
    }

    @Test
    fun attackerSuffixOpensExternal() {
        assertFalse(CustomBrowser.staysOnBaseHost("example.com.attacker.tld", "example.com"))
    }

    @Test
    fun differentHostOpensExternal() {
        assertFalse(CustomBrowser.staysOnBaseHost("other.org", "example.com"))
    }

    @Test
    fun nullHostsOpenExternal() {
        assertFalse(CustomBrowser.staysOnBaseHost(null, "example.com"))
        assertFalse(CustomBrowser.staysOnBaseHost("example.com", null))
    }
}
