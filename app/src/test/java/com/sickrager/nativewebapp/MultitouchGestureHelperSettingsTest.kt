package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.helper.MultitouchGestureHelper
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Action
import com.sickrager.nativewebapp.helper.MultitouchGestureHelper.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetische JVM-Tests für die einstellungsabhängigen Entscheidungen von
 * [MultitouchGestureHelper] (refs #249, Teil 2): Drei-Finger-Vorrang, Fallback
 * auf Zwei-Finger, Reload-Richtung und das Verhalten über Gestengrenzen
 * hinweg. Reine Testergänzung ohne Android-Abhängigkeiten.
 */
class MultitouchGestureHelperSettingsTest {

    private val threshold = 50f

    private fun settings(twoFinger: Boolean, threeFinger: Boolean, reload: Boolean) = Settings(
        isTwoFingerMultitouch = twoFinger,
        isThreeFingerMultitouch = threeFinger,
        isMultitouchReload = reload
    )

    private fun swipeLeft(helper: MultitouchGestureHelper) {
        helper.onPointerDown(500f, 0f)
        helper.onMove(100f, 0f)
    }

    private fun swipeRight(helper: MultitouchGestureHelper) {
        helper.onPointerDown(100f, 0f)
        helper.onMove(500f, 0f)
    }

    @Test
    fun threeFingerSwipeLeftOpensPredecessorWithPrecedence() {
        val helper = MultitouchGestureHelper(threshold)
        swipeLeft(helper)
        val result = helper.onPointerUp(3, settings(twoFinger = true, threeFinger = true, reload = false))
        assertTrue(result.consumed)
        assertEquals(Action.OPEN_PREDECESSOR, result.action)
    }

    @Test
    fun threeFingerSwipeRightOpensSuccessor() {
        val helper = MultitouchGestureHelper(threshold)
        swipeRight(helper)
        val result = helper.onPointerUp(3, settings(twoFinger = false, threeFinger = true, reload = false))
        assertEquals(Action.OPEN_SUCCESSOR, result.action)
    }

    @Test
    fun threeFingerWithDisabledSettingFallsBackToTwoFinger() {
        val helper = MultitouchGestureHelper(threshold)
        swipeLeft(helper)
        val result = helper.onPointerUp(3, settings(twoFinger = true, threeFinger = false, reload = false))
        assertEquals(Action.GO_FORWARD, result.action)
    }

    @Test
    fun verticalSwipeDownReloadsWhenEnabled() {
        val helper = MultitouchGestureHelper(threshold)
        helper.onPointerDown(0f, 100f)
        helper.onMove(0f, 500f)
        val result = helper.onPointerUp(2, settings(twoFinger = false, threeFinger = false, reload = true))
        assertTrue(result.consumed)
        assertEquals(Action.RELOAD, result.action)
    }

    @Test
    fun verticalSwipeUpIsConsumedWithoutReload() {
        val helper = MultitouchGestureHelper(threshold)
        helper.onPointerDown(0f, 500f)
        helper.onMove(0f, 100f)
        val result = helper.onPointerUp(2, settings(twoFinger = false, threeFinger = false, reload = true))
        assertTrue(result.consumed)
        assertEquals(Action.NONE, result.action)
    }

    @Test
    fun verticalSwipeWithoutReloadSettingIsNotConsumed() {
        val helper = MultitouchGestureHelper(threshold)
        helper.onPointerDown(0f, 100f)
        helper.onMove(0f, 500f)
        val result = helper.onPointerUp(2, settings(twoFinger = false, threeFinger = false, reload = false))
        assertFalse(result.consumed)
        assertEquals(Action.NONE, result.action)
    }

    @Test
    fun horizontalDecisionWinsOverReload() {
        val helper = MultitouchGestureHelper(threshold)
        helper.onPointerDown(500f, 100f)
        helper.onMove(100f, 500f)
        val result = helper.onPointerUp(2, settings(twoFinger = true, threeFinger = false, reload = true))
        assertEquals(Action.GO_FORWARD, result.action)
    }

    @Test
    fun stopCoordinatesSurviveGestureBoundaryAsInOriginal() {
        val helper = MultitouchGestureHelper(threshold)
        swipeRight(helper)
        val first = helper.onPointerUp(2, settings(twoFinger = true, threeFinger = false, reload = false))
        assertEquals(Action.BACK, first.action)
        // Neuer Pointer-Down ohne Move: Der ursprüngliche Listener setzt die
        // Stoppkoordinaten nicht zurück, es gilt weiter stopX = 500.
        helper.onPointerDown(400f, 0f)
        val result = helper.onPointerUp(2, settings(twoFinger = true, threeFinger = false, reload = false))
        assertEquals(Action.BACK, result.action)
    }
}
