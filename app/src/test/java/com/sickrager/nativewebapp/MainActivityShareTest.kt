package com.sickrager.nativewebapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Hermetic tests for the URL extraction from ACTION_SEND text (resolves #266).
 * Pure JVM, no Android framework.
 */
class MainActivityShareTest {

    @Test
    fun plainUrlIsExtracted() {
        assertEquals("https://example.com", MainActivity.extractFirstUrl("https://example.com"))
    }

    @Test
    fun firstUrlOfMultipleIsUsed() {
        assertEquals(
            "https://first.example.com",
            MainActivity.extractFirstUrl("Sieh dir https://first.example.com und https://second.example.com an")
        )
    }

    @Test
    fun urlSurroundedByTextIsExtracted() {
        assertEquals(
            "https://example.com/article",
            MainActivity.extractFirstUrl("Schau mal: https://example.com/article sehr interessant!")
        )
    }

    @Test
    fun trailingPunctuationIsTrimmed() {
        assertEquals("https://example.com", MainActivity.extractFirstUrl("https://example.com."))
        assertEquals("https://example.com", MainActivity.extractFirstUrl("(https://example.com)"))
    }

    @Test
    fun httpUrlIsExtracted() {
        assertEquals("http://example.com", MainActivity.extractFirstUrl("http://example.com"))
    }

    @Test
    fun textWithoutUrlReturnsNull() {
        assertNull(MainActivity.extractFirstUrl("Hallo Welt, kein Link dabei."))
        assertNull(MainActivity.extractFirstUrl(""))
    }

    @Test
    fun urlWithQueryAndFragmentIsKept() {
        assertEquals(
            "https://example.com/a?b=1&c=2#top",
            MainActivity.extractFirstUrl("Link: https://example.com/a?b=1&c=2#top, Ende")
        )
    }
}
