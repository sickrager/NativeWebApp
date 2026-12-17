package com.sickrager.nativewebapp.helper

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the blob fetch script of WebViewDownloadHelper (refs
 * #268, step 1): placeholders must be filled completely and the URL must be
 * JSON-quoted so quotes and special characters in blob URLs survive the
 * embedded script (rule 9's lesson for HTML/JS fixtures). Pure JVM; the real
 * org.json is on the unit-test classpath.
 */
class WebViewDownloadHelperScriptTest {

    @Test
    fun placeholdersAreFilledCompletely() {
        val script = WebViewDownloadHelper.buildBlobFetchScript("token123", 67108864L, "blob:https://example.org/uuid")
        assertTrue(script.contains("var t = 'token123',"))
        assertTrue(script.contains("m = 67108864,"))
        assertTrue(script.contains("u = \"blob:https://example.org/uuid\";"))
        assertEquals(0, Regex("__TOKEN__|__MAX_BYTES__|__URL__").findAll(script).count())
    }

    @Test
    fun urlIsJsonQuoted() {
        val url = "blob:https://example.org/a'b\"c"
        val script = WebViewDownloadHelper.buildBlobFetchScript("t", 64L, url)
        assertTrue(script.contains("u = " + JSONObject.quote(url) + ";"))
    }

    @Test
    fun scriptKeepsBridgeContract() {
        val script = WebViewDownloadHelper.buildBlobFetchScript("t", 64L, "blob:x")
        // failure paths and the size limit must remain wired to the bridge
        assertTrue(script.contains("NativeWebAppBlob.deliver(t, '', -1)"))
        assertTrue(script.contains("NativeWebAppBlob.deliver(t, '', b.size)"))
        assertTrue(script.contains("if (b.size > m)"))
    }
}
