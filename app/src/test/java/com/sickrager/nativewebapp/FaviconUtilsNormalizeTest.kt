package com.sickrager.nativewebapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import com.sickrager.nativewebapp.util.FaviconUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Hermetic tests for FaviconUtils.normalize (refs #302): a non-square
 * favicon must be padded to the square target (contain) instead of being
 * center cropped, so wide logos keep their edges. Robolectric density is
 * 1.0, so the target is ICON_PX = 64px. No network access.
 */
@RunWith(RobolectricTestRunner::class)
class FaviconUtilsNormalizeTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    private fun filledBitmap(w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.RED)
        return bmp
    }

    @Test
    fun squareIconIsReturnedAtLeastAtTargetSize() {
        val out = FaviconUtils.normalize(context, filledBitmap(32, 32)) as BitmapDrawable
        assertEquals(64, out.bitmap.width)
        assertEquals(64, out.bitmap.height)
    }

    @Test
    fun wideIconIsPaddedNotCropped() {
        // 100x50 -> scaled content 64x32, centered with 16px padding top and
        // bottom; the horizontal edges of the logo must survive (no crop).
        val out = FaviconUtils.normalize(context, filledBitmap(100, 50)) as BitmapDrawable
        val bmp = out.bitmap
        assertEquals(64, bmp.width)
        assertEquals(64, bmp.height)
        // padding rows are transparent
        assertEquals(Color.TRANSPARENT, bmp.getPixel(32, 4))
        assertEquals(Color.TRANSPARENT, bmp.getPixel(32, 60))
        // centered content is opaque
        assertTrue(Color.alpha(bmp.getPixel(32, 32)) == 255)
        // left and right edge of the content are opaque (crop would have cut them)
        assertTrue(Color.alpha(bmp.getPixel(1, 32)) == 255)
        assertTrue(Color.alpha(bmp.getPixel(62, 32)) == 255)
    }

    @Test
    fun tallIconIsPaddedNotCropped() {
        // 50x100 -> scaled content 32x64, centered with 16px padding left and
        // right; the vertical edges of the logo must survive.
        val out = FaviconUtils.normalize(context, filledBitmap(50, 100)) as BitmapDrawable
        val bmp = out.bitmap
        assertEquals(64, bmp.width)
        assertEquals(64, bmp.height)
        assertEquals(Color.TRANSPARENT, bmp.getPixel(4, 32))
        assertEquals(Color.TRANSPARENT, bmp.getPixel(60, 32))
        assertTrue(Color.alpha(bmp.getPixel(32, 32)) == 255)
        assertTrue(Color.alpha(bmp.getPixel(32, 1)) == 255)
        assertTrue(Color.alpha(bmp.getPixel(32, 62)) == 255)
    }

    @Test
    fun largeSquareIconIsReturnedUnscaled() {
        val source = filledBitmap(128, 128)
        val out = FaviconUtils.normalize(context, source) as BitmapDrawable
        assertEquals(128, out.bitmap.width)
        assertEquals(128, out.bitmap.height)
    }
}
