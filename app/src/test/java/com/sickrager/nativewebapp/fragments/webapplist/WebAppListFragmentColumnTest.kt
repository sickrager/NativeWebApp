package com.sickrager.nativewebapp.fragments.webapplist

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Hermetic tests for the tile grid column count (refs #260, regression fix
 * for the v1.15.3 device check: the two-pane list pane kept the column count
 * computed for the full window width, which squeezed the tiles in the narrow
 * 340dp pane). Pure JVM, no Android framework.
 */
class WebAppListFragmentColumnTest {

    @Test
    fun narrowTwoPaneListGetsThreeColumns() {
        // 340dp two-pane list width at 2.0 density = 680px -> 3 columns
        assertEquals(3, WebAppListFragment.computeColumnCount(680, 2.0f))
    }

    @Test
    fun phoneListWidthGetsThreeColumns() {
        // 1080px at 3.0 density = 360dp -> 3 columns
        assertEquals(3, WebAppListFragment.computeColumnCount(1080, 3.0f))
    }

    @Test
    fun fullTabletWidthGetsElevenColumns() {
        // 2560px at 2.0 density = 1280dp -> 11 columns
        assertEquals(11, WebAppListFragment.computeColumnCount(2560, 2.0f))
    }

    @Test
    fun zeroWidthBeforeFirstLayoutFallsBackToTwo() {
        assertEquals(2, WebAppListFragment.computeColumnCount(0, 2.0f))
    }

    @Test
    fun tinyWidthNeverGoesBelowTwoColumns() {
        assertEquals(2, WebAppListFragment.computeColumnCount(100, 2.0f))
    }
}
