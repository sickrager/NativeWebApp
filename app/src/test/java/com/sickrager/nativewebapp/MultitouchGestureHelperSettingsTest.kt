package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.MultitouchGestureHelper
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Action
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Pointer
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Settings
import org.junit.Assert.assertEquals
import org.junit.Test

/** Hermetische Tests für Einstellungsvorrang und Gestengrenzen (refs #351). */
class MultitouchGestureHelperSettingsTest {

    private fun settings(twoFinger: Boolean, threeFinger: Boolean) = Settings(
        isTwoFingerMultitouch = twoFinger,
        isThreeFingerMultitouch = threeFinger
    )

    private fun pointers(count: Int, x: Float): List<Pointer> =
        (0 until count).map { index -> Pointer(index, x, 100f + index * 200f) }

    private fun swipe(
        helper: MultitouchGestureHelper,
        start: List<Pointer>,
        end: List<Pointer>
    ) {
        helper.onDown()
        helper.onPointerDown(start)
        helper.onMove(end)
        helper.onPointerUp(end, start.first().id)
    }

    @Test
    fun threeFingerSwipeLeftOpensPredecessorWithPrecedence() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(3, 500f), pointers(3, 100f))
        val result = helper.onUp(settings(twoFinger = true, threeFinger = true))
        assertEquals(Action.OPEN_PREDECESSOR, result)
    }

    @Test
    fun threeFingerSwipeRightOpensSuccessor() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(3, 100f), pointers(3, 500f))
        val result = helper.onUp(settings(twoFinger = false, threeFinger = true))
        assertEquals(Action.OPEN_SUCCESSOR, result)
    }

    @Test
    fun threeFingerWithDisabledSettingFallsBackToTwoFinger() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(3, 500f), pointers(3, 100f))
        val result = helper.onUp(settings(twoFinger = true, threeFinger = false))
        assertEquals(Action.GO_FORWARD, result)
    }

    @Test
    fun horizontalSwipeWithDisabledSettingsHasNoAction() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(2, 500f), pointers(2, 100f))
        val result = helper.onUp(settings(twoFinger = false, threeFinger = false))
        assertEquals(Action.NONE, result)
    }

    @Test
    fun twoFingerSwipeDoesNotUseThreeFingerSetting() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(2, 500f), pointers(2, 100f))
        val result = helper.onUp(settings(twoFinger = false, threeFinger = true))
        assertEquals(Action.NONE, result)
    }

    @Test
    fun additionalPointerStartsNewReferenceGeometry() {
        val helper = MultitouchGestureHelper(50f)
        helper.onDown()
        helper.onPointerDown(pointers(2, 500f))
        helper.onPointerDown(pointers(3, 500f))
        helper.onMove(pointers(3, 100f))
        helper.onPointerUp(pointers(3, 100f), 0)
        val result = helper.onUp(settings(twoFinger = true, threeFinger = true))
        assertEquals(Action.OPEN_PREDECESSOR, result)
    }

    @Test
    fun inconsistentPointerIdsCancelGesture() {
        val helper = MultitouchGestureHelper(50f)
        val start = pointers(2, 500f)
        val end = listOf(Pointer(0, 100f, 100f), Pointer(9, 100f, 300f))
        helper.onDown()
        helper.onPointerDown(start)
        helper.onMove(end)
        helper.onPointerUp(end, 9)
        val result = helper.onUp(settings(twoFinger = true, threeFinger = true))
        assertEquals(Action.NONE, result)
    }
}
