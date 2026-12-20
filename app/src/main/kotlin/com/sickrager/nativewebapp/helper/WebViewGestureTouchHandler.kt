package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.view.View
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.model.WebApp

/**
 * Fachliche Gestenbeobachtung hinter dem WebView-Dispatch (refs #351).
 *
 * Diese Klasse ist bewusst kein View.OnTouchListener mehr. Sie konsumiert
 * keine Pointer-Ereignisse und führt eine erkannte Navigation erst nach dem
 * vollständigen Dispatch des DiagnosticFrameLayout aus.
 */
class WebViewGestureTouchHandler internal constructor(
    private val desktopProvider: () -> Boolean,
    private val settingsProvider: () -> GlobalSettings,
    threshold: Float,
    private val actionExecutor: (MultitouchGestureHelper.Action) -> Unit
) {

    private val gestureHelper = MultitouchGestureHelper(threshold)

    /** Wertet das bereits an die WebView weitergeleitete Ereignis nur beobachtend aus. */
    fun onTouchEvent(view: View, event: MotionEvent) {
        if (desktopProvider()) {
            gestureHelper.reset()
            TouchDiagnostics.logEvent("Gesture.desktop", event, view, "consumed=false")
            return
        }
        val pointers = pointers(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                gestureHelper.onDown()
                TouchDiagnostics.logEvent("Helper.down", event, view, "consumed=false")
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                gestureHelper.onPointerDown(pointers)
                TouchDiagnostics.logEvent("Helper.pointerDown", event, view, "consumed=false")
            }
            MotionEvent.ACTION_MOVE -> {
                gestureHelper.onMove(pointers)
                TouchDiagnostics.logEvent("Helper.move", event, view, "consumed=false")
            }
            MotionEvent.ACTION_POINTER_UP -> {
                gestureHelper.onPointerUp(pointers, event.getPointerId(event.actionIndex))
                TouchDiagnostics.logEvent("Helper.pointerUp", event, view, "consumed=false")
            }
            MotionEvent.ACTION_UP -> finishGesture(view, event)
            MotionEvent.ACTION_CANCEL -> {
                gestureHelper.onCancel()
                TouchDiagnostics.logEvent("Helper.cancel", event, view, "consumed=false")
            }
        }
    }

    private fun finishGesture(view: View, event: MotionEvent) {
        val settings = settingsProvider()
        val action = gestureHelper.onUp(
            MultitouchGestureHelper.Settings(
                isTwoFingerMultitouch = settings.isTwoFingerMultitouch,
                isThreeFingerMultitouch = settings.isThreeFingerMultitouch
            )
        )
        TouchDiagnostics.logEvent(
            "Helper.up",
            event,
            view,
            "action=$action consumed=false twoFinger=${settings.isTwoFingerMultitouch} " +
                "threeFinger=${settings.isThreeFingerMultitouch}"
        )
        if (action != MultitouchGestureHelper.Action.NONE) actionExecutor(action)
    }

    private fun pointers(event: MotionEvent): List<MultitouchGestureHelper.Pointer> =
        (0 until event.pointerCount).map { index ->
            MultitouchGestureHelper.Pointer(
                id = event.getPointerId(index),
                x = event.getX(index),
                y = event.getY(index)
            )
        }

    companion object {
        /**
         * Installiert Refresh und Gestenbeobachtung entlang der festen Layout-Hierarchie.
         * Sichtbare Zoombuttons werden ausgeblendet, Pinch-Zoom selbst bleibt unverändert.
         */
        fun install(
            view: DiagnosticWebView,
            webapp: WebApp,
            settings: GlobalSettings,
            actionExecutor: (MultitouchGestureHelper.Action) -> Unit
        ): WebViewRefreshController {
            val container = view.parent as? DiagnosticFrameLayout
                ?: error("DiagnosticWebView benötigt DiagnosticFrameLayout als Elternansicht")
            val refreshLayout = container.parent as? SwipeRefreshLayout
                ?: error("DiagnosticFrameLayout benötigt SwipeRefreshLayout als Elternansicht")
            view.settings.setDisplayZoomControls(false)
            view.setOnTouchListener(null)
            val refreshController = WebViewRefreshController.install(
                refreshLayout,
                container,
                { view },
                { DataManager.getInstance().settings.isMultitouchReload },
                { actionExecutor(MultitouchGestureHelper.Action.RELOAD) }
            )
            val threshold = MultitouchGestureHelper.DEFAULT_THRESHOLD_DP *
                view.resources.displayMetrics.density
            val handler = WebViewGestureTouchHandler(
                desktopProvider = { webapp.isRequestDesktop },
                settingsProvider = { DataManager.getInstance().settings },
                threshold = threshold,
                actionExecutor = actionExecutor
            )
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
            container.setGestureTouchHandler(handler::onTouchEvent)
            return refreshController
        }
    }
}
