package com.sickrager.nativewebapp

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

/**
 * Hermetic replacement for the former live-website favicon tests (refs #163):
 * ShortcutDialogFragment's network seams (fetchDocument / fetchBody) are
 * replaced with fixture documents, so the parsing logic is verified without
 * any network access.
 */
@RunWith(RobolectricTestRunner::class)
class ShortcutDialogFragmentTest {

    private class StubFragment(
        private val documents: Map<String, Document>,
        private val bodies: Map<String, String>
    ) : ShortcutDialogFragment() {
        override fun fetchDocument(url: String): Document =
            documents[url] ?: throw IOException("No fixture document for $url")

        override fun fetchBody(url: String): String =
            bodies[url] ?: throw IOException("No fixture body for $url")
    }

    private fun html(title: String? = null, manifestHref: String? = null, iconHref: String? = null, metaRefresh: String? = null): String {
        val head = StringBuilder("<html><head>")
        // Single quotes inside the value must be entity-encoded, otherwise they
        // would terminate the single-quoted HTML attribute prematurely.
        if (metaRefresh != null) head.append("<meta http-equiv='refresh' content='").append(metaRefresh.replace("'", "&apos;")).append("'>")
        if (manifestHref != null) head.append("<link rel='manifest' href='").append(manifestHref).append("'>")
        if (iconHref != null) head.append("<link rel='icon' href='").append(iconHref).append("' sizes='192x192'>")
        if (title != null) head.append("<title>").append(title).append("</title>")
        head.append("</head><body></body></html>")
        return head.toString()
    }

    @Test
    fun manifestProvidesTitleStartUrlAndFavicon() {
        val fragment = StubFragment(
            documents = mapOf(
                "https://example.com" to Jsoup.parse(html(title = "HTML title", manifestHref = "/manifest.json"), "https://example.com")
            ),
            bodies = mapOf(
                "https://example.com/manifest.json" to
                    "{\"name\": \"Example App\", \"start_url\": \"/app\", \"icons\": [{\"src\": \"/icons/icon-240.png\", \"sizes\": \"240x240\"}]}"
            )
        )
        val result = fragment.fetchWebappData("https://example.com")
        assertEquals("Example App", result[1])
        assertEquals("https://example.com/app", result[2])
        assertEquals("https://example.com/icons/icon-240.png", result[0])
    }

    @Test
    fun htmlTitleAndRelIconAreUsedWithoutManifest() {
        val fragment = StubFragment(
            documents = mapOf(
                "https://example.com" to Jsoup.parse(html(title = "Example", iconHref = "/favicon.png"), "https://example.com")
            ),
            bodies = emptyMap()
        )
        val result = fragment.fetchWebappData("https://example.com")
        assertEquals("Example", result[1])
        assertEquals("https://example.com/favicon.png", result[0])
        assertNull(result[2])
    }

    @Test
    fun noIconCandidatesLeavesFaviconEmpty() {
        val fragment = StubFragment(
            documents = mapOf(
                "https://example.com" to Jsoup.parse(html(title = "Example"), "https://example.com")
            ),
            bodies = emptyMap()
        )
        val result = fragment.fetchWebappData("https://example.com")
        assertEquals("Example", result[1])
        assertNull(result[0])
    }

    @Test
    fun metaRefreshRedirectIsFollowed() {
        val fragment = StubFragment(
            documents = mapOf(
                "https://example.com" to Jsoup.parse(html(metaRefresh = "0; URL='https://example.org/'"), "https://example.com"),
                "https://example.org/" to Jsoup.parse(html(title = "Redirected", iconHref = "/icon.png"), "https://example.org/")
            ),
            bodies = emptyMap()
        )
        val result = fragment.fetchWebappData("https://example.com")
        assertEquals("Redirected", result[1])
        assertEquals("https://example.org/icon.png", result[0])
    }

    @Test
    fun unreachableSiteYieldsNoResults() {
        val fragment = StubFragment(documents = emptyMap(), bodies = emptyMap())
        val result = fragment.fetchWebappData("https://unreachable.example")
        assertNull(result[0])
        assertNull(result[1])
        assertNull(result[2])
    }
}
