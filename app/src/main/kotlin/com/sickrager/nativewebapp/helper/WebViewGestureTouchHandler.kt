package com.sickrager.nativewebapp.helper

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.model.WebApp

/**
 * Fachlicher Gesten-Handler aus WebViewActivity, unverändert ausgelagert (refs #343).
 *
 * MultitouchGestureHelper, Einstellungen, Protokollstationen und die Reihenfolge
 * der Aktionsausführung bleiben erhalten. Die Activity führt weiterhin alle
 * Navigations- und Reload-Aktionen über den übergebenen Callback aus.
 */
class WebViewGestureTouchHandler private constructor(
    private val webappID: Int,
    private val actionExecutor: (MultitouchGestureHelper.Action) -> Unit
) : View.OnTouchListener {

    private val gestureHelper = MultitouchGestureHelper()

    /** Wie bisher in setupWebView: keine zusätzliche Klick-Konsumierung einführen. */
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent("Listener", event, view)
        val webapp = DataManager.getInstance().getWebApp(webappID)!!
        val action = event.action and MotionEvent.ACTION_MASK
        if (webapp.isRequestDesktop) {
            return handleDesktop(view, event, action)
        }
        val consumed = handleGesture(view, event, action)
        TouchDiagnostics.logEvent("Listener.result", event, view, "handled=$consumed")
        return consumed
    }

    private fun handleDesktop(view: View, event: MotionEvent, action: Int): Boolean {
        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) {
            TouchDiagnostics.logEvent("Listener.desktop", event, view, "verworfen=true")
        }
        TouchDiagnostics.logEvent("Listener.result", event, view, "handled=false")
        return false
    }

    private fun handleGesture(view: View, event: MotionEvent, action: Int): Boolean {
        var consumed = false
        when (action) {
            MotionEvent.ACTION_POINTER_DOWN -> {
                consumed = gestureHelper.onPointerDown(event.getX(0), event.getY(0)).consumed
                TouchDiagnostics.logEvent("Helper.pointerDown", event, view, "consumed=$consumed")
            }
            MotionEvent.ACTION_POINTER_UP -> {
                consumed = handlePointerUp(view, event)
            }
            MotionEvent.ACTION_MOVE -> {
                consumed = gestureHelper.onMove(event.getX(0), event.getY(0)).consumed
                TouchDiagnostics.logEvent("Helper.move", event, view, "consumed=$consumed")
            }
        }
        return consumed
    }

    private fun handlePointerUp(view: View, event: MotionEvent): Boolean {
        val settings = DataManager.getInstance().settings
        val result = gestureHelper.onPointerUp(
            event.pointerCount,
            MultitouchGestureHelper.Settings(
                isTwoFingerMultitouch = settings.isTwoFingerMultitouch,
                isThreeFingerMultitouch = settings.isThreeFingerMultitouch,
                isMultitouchReload = settings.isMultitouchReload
            )
        )
        TouchDiagnostics.logEvent(
            "Helper.pointerUp",
            event,
            view,
            "action=${result.action} consumed=${result.consumed} " +
                "twoFinger=${settings.isTwoFingerMultitouch} " +
                "threeFinger=${settings.isThreeFingerMultitouch} " +
                "reload=${settings.isMultitouchReload}"
        )
        actionExecutor(result.action)
        return result.consumed
    }

    companion object {
        /** Installiert den persistenten Handler und protokolliert den Registrierungskontext. */
        fun install(
            view: DiagnosticWebView,
            webapp: WebApp,
            settings: GlobalSettings,
            actionExecutor: (MultitouchGestureHelper.Action) -> Unit
        ) {
            val handler = WebViewGestureTouchHandler(webapp.ID, actionExecutor)
            TouchDiagnostics.logListenerRegistration(
                TouchDiagnostics.ListenerRegistration(
                    view = view,
                    viewName = view.resources.getResourceEntryName(view.id),
                    desktop = webapp.isRequestDesktop,
                    settings = settings,
                    zoom = TouchDiagnostics.ZoomState(
                        enabled = webapp.isEnableZooming,
                        support = view.settings.supportZoom(),
                        builtInControls = view.settings.builtInZoomControls,
                        displayControls = view.settings.displayZoomControls
                    )
                )
            )
            view.setGestureTouchListener(handler)
        }
    }
}
