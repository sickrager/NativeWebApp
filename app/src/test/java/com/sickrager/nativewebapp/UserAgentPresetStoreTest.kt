package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.UserAgentPresetStore
import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the user agent preset deduplication (fixes #269).
 * The source pages list several UA variants of the same browser major
 * version per platform, and headings like "Windows 10" and "Windows 11"
 * both normalise to "Windows"; the spinner must not show such entries
 * more than once.
 */
class UserAgentPresetStoreTest {

    private fun page(): org.jsoup.nodes.Document = Jsoup.parse(
        """
        <html><body>
        <h2>Latest Chrome on Windows 10 User Agents</h2>
        <ul>
        <li>Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36</li>
        <li>Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.7204.97 Safari/537.36</li>
        </ul>
        <h2>Latest Chrome on Windows 11 User Agents</h2>
        <ul>
        <li>Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.7300.0 Safari/537.36</li>
        </ul>
        <h2>Latest Chrome on macOS User Agents</h2>
        <ul>
        <li>Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36</li>
        </ul>
        </body></html>
        """.trimIndent()
    )

    @Test
    fun duplicatesWithSameLabelAndPlatformCollapseToOneEntry() {
        val parsed = UserAgentPresetStore.parsePage("Chrome", page())
        // Three Windows variants parse to the same visible key.
        assertEquals(4, parsed.size)

        val sorted = UserAgentPresetStore.sort(parsed)
        val windowsEntries = sorted.filter { it.platform == "Windows" }
        assertEquals(
            "Sichtbar identische Einträge (Label+Plattform) dürfen nur einmal erscheinen",
            1,
            windowsEntries.size
        )
    }

    @Test
    fun identicalValuesAreFilteredAcrossKeys() {
        val presets = listOf(
            com.sickrager.nativewebapp.util.UserAgentPreset("Chrome 158", "Windows", "UA-A"),
            com.sickrager.nativewebapp.util.UserAgentPreset("Edge 159", "Windows", "UA-A"),
            com.sickrager.nativewebapp.util.UserAgentPreset("Edge 159", "macOS", "UA-B")
        )
        val sorted = UserAgentPresetStore.sort(presets)
        assertEquals(2, sorted.size)
        assertTrue(sorted.none { it.platform == "macOS" && it.value == "UA-A" })
    }

    @Test
    fun displayOrderStaysStable() {
        val parsed = UserAgentPresetStore.parsePage("Chrome", page())
        val sorted = UserAgentPresetStore.sort(parsed)
        assertEquals("Windows", sorted[0].platform)
        assertEquals("macOS", sorted[1].platform)
    }
}
