package com.sickrager.nativewebapp.helper

import android.view.InputDevice
import android.view.MotionEvent

/** Erzeugt echte Mehrfinger-MotionEvents für Robolectric-Tests (refs #351). */
internal object GestureMotionEvents {

    fun obtain(
        actionMasked: Int,
        pointers: List<MultitouchGestureHelper.Pointer>,
        actionIndex: Int = 0,
        downTime: Long = 100L,
        eventTime: Long = 200L
    ): MotionEvent {
        require(pointers.isNotEmpty())
        require(actionIndex in pointers.indices)
        val properties = Array(pointers.size) { index ->
            val property = MotionEvent.PointerProperties()
            property.id = pointers[index].id
            property.toolType = MotionEvent.TOOL_TYPE_FINGER
            property
        }
        val coordinates = Array(pointers.size) { index ->
            val coords = MotionEvent.PointerCoords()
            coords.x = pointers[index].x
            coords.y = pointers[index].y
            coords.pressure = 1f
            coords.size = 1f
            coords
        }
        val action = actionMasked or (actionIndex shl MotionEvent.ACTION_POINTER_INDEX_SHIFT)
        return MotionEvent.obtain(
            downTime,
            eventTime,
            action,
            pointers.size,
            properties,
            coordinates,
            0,
            0,
            1f,
            1f,
            0,
            0,
            InputDevice.SOURCE_TOUCHSCREEN,
            0
        )
    }
}
