package com.sickrager.nativewebapp.helper

import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Robolectric-Tests für Gesten-IDs, sämtliche Pointer und den View-Zustand (refs #339). */
@RunWith(RobolectricTestRunner::class)
class TouchEventFormatterTest {

    private fun properties(id: Int) = MotionEvent.PointerProperties().apply {
        this.id = id
        toolType = MotionEvent.TOOL_TYPE_FINGER
    }

    private fun coordinates(x: Float, y: Float) = MotionEvent.PointerCoords().apply {
        this.x = x
        this.y = y
        pressure = 1f
        size = 1f
    }

    @Test
    fun gestureIdAndPointersUseStableIdsAndAllCoordinates() {
        val event = MotionEvent.obtain(
            100L,
            200L,
            MotionEvent.ACTION_MOVE,
            2,
            arrayOf(properties(7), properties(9)),
            arrayOf(coordinates(10f, 20f), coordinates(30f, 40f)),
            0,
            0,
            1f,
            1f,
            42,
            0,
            InputDevice.SOURCE_TOUCHSCREEN,
            0
        )

        assertEquals("g42-100", TouchEventFormatter.gestureId(event))
        assertEquals("7=10.0,20.0;9=30.0,40.0", TouchEventFormatter.pointers(event))
        event.recycle()
    }

    @Test
    fun viewStateIsOnlyFilledForDown() {
        val context = RuntimeEnvironment.getApplication()
        val view = View(context).apply { layout(1, 2, 101, 202) }
        val move = MotionEvent.obtain(100L, 200L, MotionEvent.ACTION_MOVE, 5f, 6f, 0)
        val down = MotionEvent.obtain(300L, 400L, MotionEvent.ACTION_DOWN, 5f, 6f, 0)

        assertEquals("", TouchEventFormatter.viewState(view, move))
        val state = TouchEventFormatter.viewState(view, down)
        assertTrue(state.contains("bounds=1,2,101,202"))
        assertTrue(state.contains("size=100x200"))
        move.recycle()
        down.recycle()
    }
}
