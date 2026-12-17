package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.UpdateCheckUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the pure version comparison of the discreet update
 * check (refs #248). No network, no Android framework.
 */
class UpdateCheckUtilsTest {

    @Test
    fun newerPatchIsNewer() {
        assertTrue(UpdateCheckUtils.isVersionNewer("v1.15.1", "1.15.0"))
    }

    @Test
    fun newerMinorIsNewer() {
        assertTrue(UpdateCheckUtils.isVersionNewer("v1.16.0", "1.15.9"))
    }

    @Test
    fun newerMajorIsNewer() {
        assertTrue(UpdateCheckUtils.isVersionNewer("v2.0.0", "1.15.0"))
    }

    @Test
    fun sameVersionIsNotNewer() {
        assertFalse(UpdateCheckUtils.isVersionNewer("v1.15.0", "1.15.0"))
    }

    @Test
    fun olderVersionIsNotNewer() {
        assertFalse(UpdateCheckUtils.isVersionNewer("v1.14.2", "1.15.0"))
    }

    @Test
    fun tagPrefixIsIgnored() {
        assertTrue(UpdateCheckUtils.isVersionNewer("1.15.1", "1.15.0"))
        assertTrue(UpdateCheckUtils.isVersionNewer("V1.15.1", "1.15.0"))
    }

    @Test
    fun differentSegmentCountsAreCompared() {
        assertTrue(UpdateCheckUtils.isVersionNewer("v1.15", "1.14.9"))
        assertFalse(UpdateCheckUtils.isVersionNewer("v1.15", "1.15.0"))
        assertTrue(UpdateCheckUtils.isVersionNewer("v1.15.0.1", "1.15.0"))
    }

    @Test
    fun preReleaseSuffixIsIgnoredForComparison() {
        assertTrue(UpdateCheckUtils.isVersionNewer("v1.15.1-beta.2", "1.15.0"))
        assertFalse(UpdateCheckUtils.isVersionNewer("v1.15.0-rc.1", "1.15.0"))
    }

    @Test
    fun nonNumericTagIsNeverNewer() {
        assertFalse(UpdateCheckUtils.isVersionNewer("latest", "1.15.0"))
        assertFalse(UpdateCheckUtils.isVersionNewer("", "1.15.0"))
    }

    @Test
    fun whitespaceIsTolerated() {
        assertTrue(UpdateCheckUtils.isVersionNewer(" v1.15.1 ", "1.15.0"))
    }
}
