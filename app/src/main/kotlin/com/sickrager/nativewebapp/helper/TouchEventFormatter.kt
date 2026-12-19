package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.view.View

/** Formatiert Touch-Kontext, ohne an der Weiterleitung oder Konsumierung teilzuhaben. */
object TouchEventFormatter {

    fun ownerId(instance: Any): String =
        "${instance::class.java.simpleName}@${System.identityHashCode(instance)}"

    /** deviceId und downTime identifizieren eine Geste über ihre Pointer-Indizes hinweg. */
    fun gestureId(event: MotionEvent): String = "g${event.deviceId}-${event.downTime}"

    /** Erfasst stabile Pointer-IDs und die Koordinaten jedes Fingers, nicht nur Index null. */
    fun pointers(event: MotionEvent): String =
        (0 until event.pointerCount).joinToString(separator = ";") { index ->
            "${event.getPointerId(index)}=${event.getX(index)},${event.getY(index)}"
        }

    /** Der aufwendige View-Zustand wird nur beim Gestenbeginn formatiert. */
    fun viewState(view: View, event: MotionEvent): String =
        if (event.action and MotionEvent.ACTION_MASK != MotionEvent.ACTION_DOWN) {
            ""
        } else {
            "bounds=${view.left},${view.top},${view.right},${view.bottom} " +
                "size=${view.width}x${view.height} visibility=${view.visibility} " +
                "shown=${view.isShown} enabled=${view.isEnabled} focus=${view.hasWindowFocus()}"
        }
}
