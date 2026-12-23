package com.sickrager.nativewebapp

import java.io.File
import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic regression tests for localized news headline wrapping (refs #367).
 * Soft hyphens provide visible, language-appropriate break opportunities while
 * responsive clamp() sizes prevent large headings from overflowing narrow WebViews.
 */
class NewsHeadlineHyphenationTest {

    private val newsDir = sequenceOf(
        File("src/main/assets/news"),
        File("app/src/main/assets/news")
    ).firstOrNull { it.isDirectory } ?: File("src/main/assets/news")

    private val expectedEulaHeadings = mapOf(
        "cs" to "Podmínky používání - Vyloučení odpovědnosti",
        "de" to "Nutzungsbedingungen - Haftungsausschluss",
        "en" to "Terms of Usage - Nonliability",
        "es" to "Términos de uso - Exención de responsabilidad",
        "fr" to "Conditions d'utilisation - Non-responsabilité",
        "hr" to "Uvjeti korištenja - Ograničenje odgovornosti",
        "hu" to "Használati feltételek - Felelősség kizárása",
        "it" to "Condizioni d'uso - Esclusione di responsabilità",
        "pt" to "Termos de uso - Isenção de responsabilidade",
        "sk" to "Podmienky používania - Vylúčenie zodpovednosti",
        "sl" to "Pogoji uporabe - Izjava o omejitvi odgovornosti",
        "uk" to "Умови використання - Відмова від відповідальності"
    )

    @Test
    fun localizedEulaHeadingsKeepTextAndUseVisibleSoftHyphens() {
        assertTrue("News asset directory not found: ${newsDir.path}", newsDir.isDirectory)
        val actualLocales = newsDir.listFiles().orEmpty().mapNotNull { file ->
            Regex("^latestUpdate_([a-z]+)\\.html$")
                .matchEntire(file.name)
                ?.groupValues
                ?.get(1)
        }.toSet()
        assertEquals(expectedEulaHeadings.keys, actualLocales)

        expectedEulaHeadings.forEach { (locale, expectedHeading) ->
            val html = File(newsDir, "latestUpdate_$locale.html").readText()
            val document = Jsoup.parse(html)
            assertEquals(locale, document.selectFirst("html")?.attr("lang"))

            val heading = document.selectFirst("article#eula h1")
            assertNotNull("Missing EULA heading for $locale", heading)
            assertEquals(
                "Visible EULA heading changed for $locale",
                expectedHeading,
                heading!!.wholeText().replace("\u00ad", "")
            )
            assertTrue("Missing soft hyphen for $locale", heading.wholeText().contains("\u00ad"))
            assertTrue("Missing raw &shy; entity for $locale", html.contains("&shy;"))
            assertFalse("Invisible <wbr> remains for $locale", html.contains("<wbr>"))
        }
    }

    @Test
    fun headlineCssUsesResponsiveSizesAndDisablesArbitraryWordBreaks() {
        val css = File(newsDir, "news.css").readText()
        assertTrue(
            "Headline rule must disable arbitrary breaks and enable manual hyphens",
            css.contains(Regex(
                "h1,\\s*h2,\\s*h3\\s*\\{[^}]*overflow-wrap:\\s*normal;" +
                    "[^}]*word-break:\\s*normal;[^}]*hyphens:\\s*manual;" +
                    "[^}]*-webkit-hyphens:\\s*manual;"
            ))
        )
        assertTrue(
            "Body text must retain emergency wrapping",
            css.contains(Regex(
                "main\\s*\\{[^}]*min-width:\\s*0;[^}]*overflow-wrap:\\s*break-word;"
            ))
        )
        assertEquals(3, Regex("font-size:\\s*clamp\\(").findAll(css).count())
        assertTrue(css.contains(Regex(
            "h1\\s*\\{[^}]*font-size:\\s*clamp\\(1\\.25rem,\\s*6vw,\\s*2em\\);"
        )))
        assertTrue(css.contains(Regex(
            "h2\\s*\\{[^}]*font-size:\\s*clamp\\(1\\.15rem,\\s*5vw,\\s*1\\.75em\\);"
        )))
        assertTrue(css.contains(Regex(
            "h3\\s*\\{[^}]*font-size:\\s*clamp\\(1rem,\\s*4vw,\\s*1\\.17em\\);"
        )))
    }

    @Test
    fun germanEulaTypoIsCorrected() {
        val html = File(newsDir, "latestUpdate_de.html").readText()
        assertFalse(html.contains("Urreberrechtsinhaber"))
        assertTrue(html.contains("Urheberrechtsinhaber"))
    }
}
