package com.sickrager.nativewebapp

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
}
