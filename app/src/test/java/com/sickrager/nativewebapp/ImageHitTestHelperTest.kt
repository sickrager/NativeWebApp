package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.ImageHitTestHelper
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Hermetische JVM-Tests für die Bild-Erkennung aus #389. */
class ImageHitTestHelperTest {

    private fun imageUrl(type: Int?, extra: String?): String? =
        ImageHitTestHelper.imageUrl(type, extra, 5, 8)

    private fun domResult(url: String?): String {
        val json = JSONObject().put("fallbackImageUrl", url ?: JSONObject.NULL).toString()
        return JSONObject.quote(json)
    }

    @Test
    fun imageTypeReturnsUrl() {
        assertEquals("https://example.test/image.png", imageUrl(5, "https://example.test/image.png"))
    }

    @Test
    fun srcImageAnchorTypeReturnsUrl() {
        assertEquals("https://example.test/image.png", imageUrl(8, "https://example.test/image.png"))
    }

    @Test
    fun nonImageTypeReturnsNull() {
        assertNull(imageUrl(7, "https://example.test/"))
    }

    @Test
    fun missingTypeReturnsNull() {
        assertNull(imageUrl(null, "https://example.test/image.png"))
    }

    @Test
    fun missingExtraReturnsNull() {
        assertNull(imageUrl(5, null))
    }

    @Test
    fun blankExtraReturnsNull() {
        assertNull(imageUrl(5, "  "))
    }

    @Test
    fun quotedDomResultReturnsHttpUrl() {
        assertEquals(
            "https://example.test/image.png",
            ImageHitTestHelper.domImageUrl(domResult("https://example.test/image.png"))
        )
    }

    @Test
    fun rawDomResultReturnsHttpsUrl() {
        val result = JSONObject().put("fallbackImageUrl", "https://example.test/image.png").toString()
        assertEquals("https://example.test/image.png", ImageHitTestHelper.domImageUrl(result))
    }

    @Test
    fun missingOrBlankDomUrlReturnsNull() {
        assertNull(ImageHitTestHelper.domImageUrl(domResult(null)))
        assertNull(ImageHitTestHelper.domImageUrl(domResult("  ")))
        assertNull(ImageHitTestHelper.domImageUrl("{}"))
    }

    @Test
    fun nonHttpDomUrlsReturnNull() {
        assertNull(ImageHitTestHelper.domImageUrl(domResult("blob:https://example.test/id")))
        assertNull(ImageHitTestHelper.domImageUrl(domResult("data:image/png;base64,AA==")))
        assertNull(ImageHitTestHelper.domImageUrl(domResult("file:///tmp/image.png")))
    }

    @Test
    fun malformedDomResultReturnsNull() {
        assertNull(ImageHitTestHelper.domImageUrl("not-json"))
        assertNull(ImageHitTestHelper.domImageUrl("\"not-an-object\""))
        assertNull(ImageHitTestHelper.domImageUrl("{\"fallbackImageUrl\":42}"))
    }
}
