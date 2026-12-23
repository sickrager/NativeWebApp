package com.sickrager.nativewebapp.helper

import io.github.edsuns.adfilter.DownloadState
import io.github.edsuns.adfilter.Filter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AdblockProviderApiHelperTest {

    @Test
    fun newFilterRequiresDownload() {
        assertTrue(shouldDownloadFilter(true, false, RECENT_UPDATE, NOW))
    }

    @Test
    fun forcedUpdateDownloadsRecentFilter() {
        assertTrue(shouldDownloadFilter(false, true, RECENT_UPDATE, NOW))
    }

    @Test
    fun recentFilterDoesNotDownloadWithoutForce() {
        assertFalse(shouldDownloadFilter(false, false, RECENT_UPDATE, NOW))
    }

    @Test
    fun oldFilterDownloadsWithoutForce() {
        assertTrue(shouldDownloadFilter(false, false, OLD_UPDATE, NOW))
    }

    @Test
    fun updateWaitsForNewTimestamp() {
        val previous = mapOf(FILTER_URL to 100L)
        val filters = listOf(mockFilter(FILTER_URL, 100L))

        assertEquals(AdblockUpdateState.RUNNING, evaluateAdblockUpdate(filters, previous))
    }

    @Test
    fun updateSucceedsWhenAllFiltersHaveNewTimestamps() {
        val previous = mapOf(FILTER_URL to 100L, SECOND_URL to 200L)
        val filters = listOf(mockFilter(FILTER_URL, 101L), mockFilter(SECOND_URL, 201L))

        assertEquals(AdblockUpdateState.SUCCESS, evaluateAdblockUpdate(filters, previous))
    }

    @Test
    fun updateFailsWhenAnyFilterFailed() {
        val previous = mapOf(FILTER_URL to 100L, SECOND_URL to 200L)
        val filters = listOf(
            mockFilter(FILTER_URL, 101L),
            mockFilter(SECOND_URL, 200L, DownloadState.FAILED)
        )

        assertEquals(AdblockUpdateState.FAILED, evaluateAdblockUpdate(filters, previous))
    }

    @Test
    fun updateWaitsForMissingFilter() {
        val previous = mapOf(FILTER_URL to 100L, SECOND_URL to 200L)
        val filters = listOf(mockFilter(FILTER_URL, 101L))

        assertEquals(AdblockUpdateState.RUNNING, evaluateAdblockUpdate(filters, previous))
    }

    private fun mockFilter(
        url: String,
        updateTime: Long,
        state: DownloadState = DownloadState.SUCCESS
    ): Filter {
        val filter = mock<Filter>()
        whenever(filter.url).thenReturn(url)
        whenever(filter.updateTime).thenReturn(updateTime)
        whenever(filter.downloadState).thenReturn(state)
        whenever(filter.hasDownloaded()).thenReturn(updateTime > 0L)
        return filter
    }

    private companion object {
        const val NOW = 1_000_000_000L
        const val DAY_MILLIS = 24L * 60L * 60L * 1_000L
        const val RECENT_UPDATE = NOW - 1_000L
        const val OLD_UPDATE = NOW - 11L * DAY_MILLIS
        const val FILTER_URL = "https://example.org/filter.txt"
        const val SECOND_URL = "https://example.org/second-filter.txt"
    }
}
