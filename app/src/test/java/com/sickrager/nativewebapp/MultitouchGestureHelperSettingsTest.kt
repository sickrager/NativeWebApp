package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.MultitouchGestureHelper
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Action
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Pointer
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Settings
import org.junit.Assert.assertEquals
import org.junit.Test

/** Hermetische Tests für Gesteneinstellungen und Gestengrenzen (refs #351, #355). */
class MultitouchGestureHelperSettingsTest {

    private fun settings(twoFinger: Boolean) = Settings(
        isTwoFingerMultitouch = twoFinger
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
    fun threeFingerSwipeLeftHasNoActionEvenWhenTwoFingerEnabled() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(3, 500f), pointers(3, 100f))
        val result = helper.onUp(settings(twoFinger = true))
        assertEquals(Action.NONE, result)
    }

    @Test
    fun threeFingerSwipeRightHasNoAction() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(3, 100f), pointers(3, 500f))
        val result = helper.onUp(settings(twoFinger = true))
        assertEquals(Action.NONE, result)
    }

    @Test
    fun twoFingerSwipeLeftTriggersGoForwardWhenEnabled() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(2, 500f), pointers(2, 100f))
        val result = helper.onUp(settings(twoFinger = true))
        assertEquals(Action.GO_FORWARD, result)
    }

    @Test
    fun horizontalSwipeWithDisabledSettingsHasNoAction() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(2, 500f), pointers(2, 100f))
        val result = helper.onUp(settings(twoFinger = false))
        assertEquals(Action.NONE, result)
    }

    @Test
    fun twoFingerSwipeRightTriggersBackWhenEnabled() {
        val helper = MultitouchGestureHelper(50f)
        swipe(helper, pointers(2, 100f), pointers(2, 500f))
        val result = helper.onUp(settings(twoFinger = true))
        assertEquals(Action.BACK, result)
    }

    @Test
    fun additionalPointerPreventsTwoFingerAction() {
        val helper = MultitouchGestureHelper(50f)
        helper.onDown()
        helper.onPointerDown(pointers(2, 500f))
        helper.onPointerDown(pointers(3, 500f))
        helper.onMove(pointers(3, 100f))
        helper.onPointerUp(pointers(3, 100f), 0)
        val result = helper.onUp(settings(twoFinger = true))
        assertEquals(Action.NONE, result)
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
        val result = helper.onUp(settings(twoFinger = true))
        assertEquals(Action.NONE, result)
    }
}
