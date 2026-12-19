package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.view.View
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.util.DiagnosticLog

/** Touch-Logging außerhalb der Activity, damit deren Detekt-Größenlimit nicht überschritten wird (refs #336). */
object TouchDiagnostics {
    fun logEvent(source: String, event: MotionEvent, hasWindowFocus: Boolean, view: View? = null): MotionEvent {
        val action = event.action and MotionEvent.ACTION_MASK
        if (action == MotionEvent.ACTION_MOVE) return event
        val viewState = view?.let { " view=${it.id} shown=${it.isShown}" } ?: ""
        val coordinates = if (event.pointerCount > 0) {
            " x=${event.getX(0)} y=${event.getY(0)}"
        } else {
            ""
        }
        DiagnosticLog.i(
            "Gesten",
            "$source$viewState action=$action index=${event.actionIndex} " +
                "finger=${event.pointerCount}$coordinates focus=$hasWindowFocus"
        )
        return event
    }

    fun logListenerRegistration(view: View, viewName: String, desktop: Boolean, settings: GlobalSettings) {
        DiagnosticLog.i(
            "Gesten",
            "Listener registriert view=$viewName " +
                "visibility=${view.visibility} shown=${view.isShown} " +
                "desktop=$desktop " +
                "twoFinger=${settings.isTwoFingerMultitouch} " +
                "threeFinger=${settings.isThreeFingerMultitouch} " +
                "reload=${settings.isMultitouchReload}"
        )
    }

    fun logWindowFocus(hasFocus: Boolean) {
        DiagnosticLog.i("Gesten", "Fensterfokus=$hasFocus")
    }
}
