package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.ImageHitTestHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Hermetische JVM-Tests für die Bild-Erkennung aus #389. */
class ImageHitTestHelperTest {

    private fun imageUrl(type: Int?, extra: String?): String? =
        ImageHitTestHelper.imageUrl(type, extra, 5, 8)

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
}
