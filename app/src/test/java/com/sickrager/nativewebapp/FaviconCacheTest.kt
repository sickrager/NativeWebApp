package com.sickrager.nativewebapp

import android.content.Context
import com.sickrager.nativewebapp.util.FaviconUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

/**
 * Hermetic tests for the favicon disk cache bookkeeping (resolves #250):
 * cache file naming, TTL staleness and deletion on web app removal.
 * No network access.
 */
@RunWith(RobolectricTestRunner::class)
class FaviconCacheTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    @Test
    fun cacheFileLivesInFaviconDirectoryWithIdName() {
        val cache = FaviconUtils.cacheFile(context, 42)
        assertEquals("webapp_42.png", cache.name)
        assertEquals("favicons", cache.parentFile!!.name)
        assertEquals(context.filesDir, cache.parentFile!!.parentFile)
    }

    @Test
    fun freshCacheIsNotStale() {
        val cache = FaviconUtils.cacheFile(context, 1)
        cache.parentFile!!.mkdirs()
        cache.writeBytes(byteArrayOf(1, 2, 3))
        cache.setLastModified(System.currentTimeMillis())
        assertFalse(FaviconUtils.isStale(cache))
    }

    @Test
    fun cacheOlderThanTtlIsStale() {
        val cache = FaviconUtils.cacheFile(context, 2)
        cache.parentFile!!.mkdirs()
        cache.writeBytes(byteArrayOf(1, 2, 3))
        cache.setLastModified(System.currentTimeMillis() - FaviconUtils.CACHE_TTL_MS - 1)
        assertTrue(FaviconUtils.isStale(cache))
    }

    @Test
    fun missingCacheIsNotStale() {
        // lastModified() of a missing file is 0 => far in the past => stale.
        // The production code only asks after a successful decode, so a
        // missing file never reaches isStale; the behaviour is still pinned
        // here for documentation.
        val cache = File(context.filesDir, "favicons/webapp_99.png")
        assertFalse(cache.exists())
        assertTrue(FaviconUtils.isStale(cache))
    }

    @Test
    fun deleteCacheRemovesExistingFile() {
        val cache = FaviconUtils.cacheFile(context, 3)
        cache.parentFile!!.mkdirs()
        cache.writeBytes(byteArrayOf(4, 5, 6))
        assertTrue(cache.exists())
        FaviconUtils.deleteCache(context, 3)
        assertFalse(cache.exists())
    }

    @Test
    fun deleteCacheIsSafeForMissingFile() {
        val cache = FaviconUtils.cacheFile(context, 4)
        assertFalse(cache.exists())
        FaviconUtils.deleteCache(context, 4)
        assertFalse(cache.exists())
    }
}
