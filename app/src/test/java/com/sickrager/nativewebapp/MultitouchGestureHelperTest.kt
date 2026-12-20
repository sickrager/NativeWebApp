package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.MultitouchGestureHelper
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Action
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Pointer
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Settings
import org.junit.Assert.assertEquals
import org.junit.Test

/** Hermetische Regressionstests für stabile Pointer und Pinch-Unterdrückung (refs #351). */
class MultitouchGestureHelperTest {

    private val twoFinger = Settings(
        isTwoFingerMultitouch = true,
        isThreeFingerMultitouch = false
    )

    private fun pointer(id: Int, x: Float, y: Float) = Pointer(id, x, y)

    private fun swipe(
        start: List<Pointer>,
        end: List<Pointer>,
        liftedPointerId: Int = start.first().id,
        threshold: Float = 50f,
        settings: Settings = twoFinger
    ): Action {
        val helper = MultitouchGestureHelper(threshold)
        helper.onDown()
        helper.onPointerDown(start)
        helper.onMove(end)
        helper.onPointerUp(end, liftedPointerId)
        return helper.onUp(settings)
    }

    @Test
    fun twoFingerSwipeLeftTriggersGoForward() {
        val start = listOf(pointer(0, 500f, 100f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f, 100f), pointer(1, 100f, 300f))
        assertEquals(Action.GO_FORWARD, swipe(start, end))
    }

    @Test
    fun twoFingerSwipeRightTriggersBack() {
        val start = listOf(pointer(0, 100f, 100f), pointer(1, 100f, 300f))
        val end = listOf(pointer(0, 500f, 100f), pointer(1, 500f, 300f))
        assertEquals(Action.BACK, swipe(start, end))
    }

    @Test
    fun swipeBelowThresholdIsIgnored() {
        val start = listOf(pointer(0, 500f, 100f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 460f, 100f), pointer(1, 460f, 300f))
        assertEquals(Action.NONE, swipe(start, end))
    }

    @Test
    fun swipeAtThresholdIsAccepted() {
        val start = listOf(pointer(0, 500f, 100f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 450f, 100f), pointer(1, 450f, 300f))
        assertEquals(Action.GO_FORWARD, swipe(start, end))
    }

    @Test
    fun swappedPointerIndicesKeepStableIdentities() {
        val start = listOf(pointer(7, 500f, 100f), pointer(3, 500f, 300f))
        val end = listOf(pointer(3, 100f, 300f), pointer(7, 100f, 100f))
        assertEquals(Action.GO_FORWARD, swipe(start, end, liftedPointerId = 3))
    }

    @Test
    fun pinchWithHorizontalCenterMovementIsIgnored() {
        val start = listOf(pointer(0, 100f, 100f), pointer(1, 300f, 100f))
        val end = listOf(pointer(0, 200f, 100f), pointer(1, 600f, 100f))
        assertEquals(Action.NONE, swipe(start, end))
    }

    @Test
    fun verticalTwoFingerMovementNeverReloads() {
        val start = listOf(pointer(0, 100f, 100f), pointer(1, 300f, 100f))
        val end = listOf(pointer(0, 100f, 500f), pointer(1, 300f, 500f))
        assertEquals(Action.NONE, swipe(start, end))
    }

    @Test
    fun cancelClearsPendingDecision() {
        val helper = MultitouchGestureHelper(50f)
        val start = listOf(pointer(0, 500f, 100f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f, 100f), pointer(1, 100f, 300f))
        helper.onDown()
        helper.onPointerDown(start)
        helper.onMove(end)
        helper.onPointerUp(end, 0)
        helper.onCancel()
        assertEquals(Action.NONE, helper.onUp(twoFinger))
    }

    @Test
    fun actionIsReturnedOnlyOnceAtFinalUp() {
        val helper = MultitouchGestureHelper(50f)
        val start = listOf(pointer(0, 500f, 100f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f, 100f), pointer(1, 100f, 300f))
        helper.onDown()
        helper.onPointerDown(start)
        helper.onMove(end)
        helper.onPointerUp(end, 0)
        assertEquals(Action.GO_FORWARD, helper.onUp(twoFinger))
        assertEquals(Action.NONE, helper.onUp(twoFinger))
    }

    @Test
    fun loggedVerticalBackCandidateIsIgnored() {
        val start = listOf(
            pointer(0, 213.0625f, 1687.6875f),
            pointer(1, 1163.875f, 750.25f)
        )
        val end = listOf(
            pointer(0, 536.3125f, 1783.375f),
            pointer(1, 740.125f, 1257.25f)
        )
        assertEquals(Action.NONE, swipe(start, end, threshold = 64f))
    }

    @Test
    fun loggedVerticalReloadCandidateIsIgnored() {
        val start = listOf(
            pointer(0, 873.5625f, 398.6875f),
            pointer(1, 597.9375f, 464.8125f)
        )
        val end = listOf(
            pointer(0, 828.875f, 1993.4375f),
            pointer(1, 585.4375f, 2056.1875f)
        )
        assertEquals(Action.NONE, swipe(start, end, threshold = 64f))
    }
}
