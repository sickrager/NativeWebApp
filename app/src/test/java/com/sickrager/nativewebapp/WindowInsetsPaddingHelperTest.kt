package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.WindowInsetsPaddingHelper
import com.sickrager.nativewebapp.helper.WindowInsetsPaddingHelper.Insets
import com.sickrager.nativewebapp.helper.WindowInsetsPaddingHelper.Padding
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Hermetische JVM-Tests für die Padding-Entscheidung von
 * [WindowInsetsPaddingHelper] (refs #249, Teil 3): Systemleisten-Padding mit
 * IME-Maximierung und Fullscreen-Verhalten ohne Leisten. Reine
 * Testergänzung ohne Android-Abhängigkeiten.
 */
class WindowInsetsPaddingHelperTest {

    private fun insets(left: Int, top: Int, right: Int, bottom: Int) = Insets(left, top, right, bottom)

    @Test
    fun showBarsUsesSystemBarInsetsOnSidesAndTop() {
        val padding = WindowInsetsPaddingHelper.resolve(true, insets(1, 2, 3, 4), insets(0, 0, 0, 0))
        assertEquals(Padding(1, 2, 3, 4), padding)
    }

    @Test
    fun showBarsKeepsBarBottomWhenItExceedsIme() {
        val padding = WindowInsetsPaddingHelper.resolve(true, insets(0, 0, 0, 48), insets(0, 0, 0, 20))
        assertEquals(48, padding.bottom)
    }

    @Test
    fun showBarsRaisesBottomToImeWhenKeyboardIsLarger() {
        val padding = WindowInsetsPaddingHelper.resolve(true, insets(0, 0, 0, 48), insets(0, 0, 0, 300))
        assertEquals(300, padding.bottom)
    }

    @Test
    fun showBarsWithEqualBottomKeepsValue() {
        val padding = WindowInsetsPaddingHelper.resolve(true, insets(0, 0, 0, 48), insets(0, 0, 0, 48))
        assertEquals(48, padding.bottom)
    }

    @Test
    fun showBarsIgnoresImeSideAndTopValues() {
        val padding = WindowInsetsPaddingHelper.resolve(true, insets(1, 2, 3, 4), insets(9, 9, 9, 4))
        assertEquals(Padding(1, 2, 3, 4), padding)
    }

    @Test
    fun fullscreenClearsSidesAndTop() {
        val padding = WindowInsetsPaddingHelper.resolve(false, insets(1, 2, 3, 4), insets(0, 0, 0, 300))
        assertEquals(Padding(0, 0, 0, 300), padding)
    }

    @Test
    fun fullscreenKeepsImeBottomEvenBelowBarBottom() {
        val padding = WindowInsetsPaddingHelper.resolve(false, insets(0, 0, 0, 48), insets(0, 0, 0, 20))
        assertEquals(20, padding.bottom)
    }

    @Test
    fun fullscreenWithoutImeProducesZeroPadding() {
        val padding = WindowInsetsPaddingHelper.resolve(false, insets(1, 2, 3, 4), insets(0, 0, 0, 0))
        assertEquals(Padding(0, 0, 0, 0), padding)
    }

    @Test
    fun showBarsHandlesSystemBarsAndIme() {
        assertEquals(3, WindowInsetsPaddingHelper.handledTypeMask(true, 1, 2))
    }

    @Test
    fun fullscreenHandlesOnlyIme() {
        assertEquals(2, WindowInsetsPaddingHelper.handledTypeMask(false, 1, 2))
    }
}
