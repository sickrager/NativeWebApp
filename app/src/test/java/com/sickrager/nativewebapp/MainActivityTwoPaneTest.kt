package com.sickrager.nativewebapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the expanded-width threshold of the two-pane switch
 * (refs #260, stage 2). The Material 3 WindowWidthSizeClass boundary is
 * 840dp: below it the app stays in the single-pane phone form, at or above
 * it the main screen shows the master/detail two-pane layout.
 * Pure JVM, no Android framework.
 */
class MainActivityTwoPaneTest {

    @Test
    fun compactPhoneWidthIsNotExpanded() {
        // 1080px at 3.0 density = 360dp (typical phone width)
        assertFalse(MainActivity.isExpandedWidth(1080f, 3.0f))
    }

    @Test
    fun mediumWidthIsNotExpanded() {
        // 600dp stays in single-pane form
        assertFalse(MainActivity.isExpandedWidth(1800f, 3.0f))
        assertFalse(MainActivity.isExpandedWidth(839.9f * 2.0f, 2.0f))
    }

    @Test
    fun expandedBoundaryIsInclusive() {
        // exactly 840dp is Expanded
        assertTrue(MainActivity.isExpandedWidth(840f * 2.0f, 2.0f))
        assertTrue(MainActivity.isExpandedWidth(840f, 1.0f))
    }

    @Test
    fun tabletWidthIsExpanded() {
        // 2560px at 2.0 density = 1280dp (typical tablet landscape)
        assertTrue(MainActivity.isExpandedWidth(2560f, 2.0f))
    }

    @Test
    fun invalidDensityIsNotExpanded() {
        assertFalse(MainActivity.isExpandedWidth(2560f, 0f))
    }

    // Relative master pane width (refs #302): 35% of the window, bounded to
    // [340dp, 560dp].

    @Test
    fun smallExpandedWindowKeepsLowerBound() {
        // 840dp window at 3.0 density = 2520px; 35% = 882px = 294dp -> 340dp lower bound
        assertEquals(1020, MainActivity.computeTwoPaneListWidthPx(2520, 3.0f))
    }

    @Test
    fun midWindowUsesRelativeShare() {
        // 987dp window at 3.0 density = 2960px; 35% = 1036px = 345dp, within bounds
        assertEquals(1036, MainActivity.computeTwoPaneListWidthPx(2960, 3.0f))
    }

    @Test
    fun hugeWindowKeepsUpperBound() {
        // 2000dp window at 2.0 density = 4000px; 35% = 1400px = 700dp -> 560dp upper bound
        assertEquals(1120, MainActivity.computeTwoPaneListWidthPx(4000, 2.0f))
    }

    @Test
    fun invalidPaneInputsFallBackToMinimum() {
        assertEquals(680, MainActivity.computeTwoPaneListWidthPx(0, 2.0f))
        assertEquals(0, MainActivity.computeTwoPaneListWidthPx(2960, 0f))
    }
}
