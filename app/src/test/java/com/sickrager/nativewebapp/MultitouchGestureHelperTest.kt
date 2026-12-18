package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.MultitouchGestureHelper
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Action
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetische JVM-Tests für die Gesten-Grundlogik von [MultitouchGestureHelper]
 * (refs #249, Teil 2): Pointer-Down/Move, Schwellwert und horizontale
 * Zwei-Finger-Entscheidungen. Reine Testergänzung ohne Android-Abhängigkeiten.
 */
class MultitouchGestureHelperTest {

    private val threshold = 50f
    private val twoFinger = Settings(
        isTwoFingerMultitouch = true,
        isThreeFingerMultitouch = false,
        isMultitouchReload = false
    )
    private val noSettings = Settings(
        isTwoFingerMultitouch = false,
        isThreeFingerMultitouch = false,
        isMultitouchReload = false
    )

    private fun newHelper() = MultitouchGestureHelper(threshold)

    @Test
    fun pointerDownConsumesEventWithoutAction() {
        val result = newHelper().onPointerDown(100f, 100f)
        assertTrue(result.consumed)
        assertEquals(Action.NONE, result.action)
    }

    @Test
    fun moveWithoutActiveSwipeIsIgnored() {
        val helper = newHelper()
        helper.onMove(1000f, 1000f)
        helper.onPointerDown(100f, 100f)
        val result = helper.onPointerUp(2, twoFinger)
        // Ohne das ignorierte Move wäre stopX = 1000 und die Richtung anders.
        assertEquals(Action.GO_FORWARD, result.action)
    }

    @Test
    fun moveDuringSwipeUpdatesStopCoordinates() {
        val helper = newHelper()
        helper.onPointerDown(500f, 0f)
        helper.onMove(100f, 0f)
        val result = helper.onPointerUp(2, twoFinger)
        assertTrue(result.consumed)
        assertEquals(Action.GO_FORWARD, result.action)
    }

    @Test
    fun swipeBelowThresholdIsNotConsumed() {
        val helper = newHelper()
        helper.onPointerDown(100f, 100f)
        helper.onMove(120f, 120f)
        val result = helper.onPointerUp(2, twoFinger)
        assertFalse(result.consumed)
        assertEquals(Action.NONE, result.action)
    }

    @Test
    fun thresholdComparisonIsExclusive() {
        val helper = newHelper()
        helper.onPointerDown(100f, 0f)
        helper.onMove(50f, 0f)
        val result = helper.onPointerUp(2, twoFinger)
        assertFalse(result.consumed)
    }

    @Test
    fun twoFingerSwipeLeftTriggersGoForward() {
        val helper = newHelper()
        helper.onPointerDown(500f, 0f)
        helper.onMove(100f, 0f)
        val result = helper.onPointerUp(2, twoFinger)
        assertTrue(result.consumed)
        assertEquals(Action.GO_FORWARD, result.action)
    }

    @Test
    fun twoFingerSwipeRightTriggersBack() {
        val helper = newHelper()
        helper.onPointerDown(100f, 0f)
        helper.onMove(500f, 0f)
        val result = helper.onPointerUp(2, twoFinger)
        assertTrue(result.consumed)
        assertEquals(Action.BACK, result.action)
    }

    @Test
    fun horizontalSwipeWithoutSettingsIsConsumedWithoutAction() {
        val helper = newHelper()
        helper.onPointerDown(500f, 0f)
        helper.onMove(100f, 0f)
        val result = helper.onPointerUp(2, noSettings)
        assertTrue(result.consumed)
        assertEquals(Action.NONE, result.action)
    }
}
