package com.sickrager.nativewebapp.fragments.webapplist

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Hermetic tests for the tile-relative favicon size (refs #302): 42% of the
 * tile width, never below the former fixed 48dp. Pure JVM, no Android
 * framework.
 */
class WebAppListAdapterIconTest {

    @Test
    fun compactTileKeepsMinimumSize() {
        // compact tile ~113dp at 3.0 density = 340px; 42% would be 142px
        // which is below the 144px minimum -> stays 48dp
        assertEquals(144, WebAppListAdapter.computeIconSizePx(340, 3.0f))
    }

    @Test
    fun twoPaneTileGrowsIcon() {
        // two-pane tile ~172dp at 3.0 density = 516px; 42% = 216px = 72dp
        assertEquals(216, WebAppListAdapter.computeIconSizePx(516, 3.0f))
    }

    @Test
    fun unsetTileWidthFallsBackToMinimum() {
        assertEquals(96, WebAppListAdapter.computeIconSizePx(0, 2.0f))
    }

    @Test
    fun invalidDensityReturnsZero() {
        assertEquals(0, WebAppListAdapter.computeIconSizePx(516, 0f))
    }
}
