package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.ImageDomDiagnostics
import java.util.Locale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hermetische Tests für die DOM-Diagnose aus #389. */
class ImageDomDiagnosticsTest {

    @Test
    fun scriptUsesInvariantDecimalNumbers() {
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            val script = ImageDomDiagnostics.buildScript(12.5f, 20.25f, 3f)
            assertTrue(script.contains("const density = 3.000;"))
            assertTrue(script.contains("const plainX = 12.500 / density;"))
            assertTrue(script.contains("const plainY = 20.250 / density;"))
            assertFalse(script.contains("__"))
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    @Test
    fun scriptContainsDomDiagnosticCandidates() {
        val script = ImageDomDiagnostics.buildScript(10f, 20f, 2f)
        assertTrue(script.contains("window.visualViewport"))
        assertTrue(script.contains("document.elementFromPoint(plainX, plainY)"))
        assertTrue(script.contains("document.elementFromPoint(visualX, visualY)"))
        assertTrue(script.contains("currentSrc"))
        assertTrue(script.contains("backgroundImage"))
        assertTrue(script.contains("querySelectorAll"))
    }

    @Test
    fun scriptContainsElementStackAndPageUrl() {
        val script = ImageDomDiagnostics.buildScript(10f, 20f, 2f)
        assertTrue(script.contains("document.elementsFromPoint(visualX, visualY)"))
        assertTrue(script.contains(".slice(0, 8).map(describe)"))
        assertTrue(script.contains("stack: stack"))
        assertTrue(script.contains("url: short(window.location.href)"))
    }

    @Test
    fun scriptContainsGeometricImageFallback() {
        val script = ImageDomDiagnostics.buildScript(10f, 20f, 2f)
        assertTrue(script.contains("const fallbackImageCandidate = imageNodes.find"))
        assertTrue(script.contains("visualHit.querySelectorAll('img')"))
        assertTrue(script.contains("visualX >= rect.left"))
        assertTrue(script.contains("visualY >= rect.top"))
        assertTrue(script.contains("rect.width > 0 && rect.height > 0"))
        assertTrue(script.contains("fallbackImageUrl: fallbackImageCandidate"))
        assertTrue(script.contains("fallbackImageCandidate.currentSrc || fallbackImageCandidate.src"))
        assertTrue(script.contains("pointerEvents wird absichtlich nicht gefiltert"))
    }

    @Test
    fun invalidNumbersAreSanitized() {
        val script = ImageDomDiagnostics.buildScript(Float.NaN, Float.POSITIVE_INFINITY, 0f)
        assertTrue(script.contains("const density = 1.000;"))
        assertTrue(script.contains("const plainX = 0.000 / density;"))
        assertTrue(script.contains("const plainY = 0.000 / density;"))
        assertFalse(script.contains("NaN"))
        assertFalse(script.contains("Infinity"))
    }
}
