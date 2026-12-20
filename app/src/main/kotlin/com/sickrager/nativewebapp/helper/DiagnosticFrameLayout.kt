package com.sickrager.nativewebapp.helper

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout

/**
 * Beobachtender Container für die Gestenkette (refs #339, #351).
 *
 * Die fachliche Gestenbeobachtung läuft erst nach dem vollständigen Child-
 * Dispatch. Dadurch erhält die WebView jeden Pointer-Strom unverändert. Das
 * Parent ist zunächst gesperrt und wird erst für eine eindeutige Ein-Finger-
 * Pull-Geste freigegeben. Ab einem weiteren Finger bleibt es bis zum finalen
 * UP oder CANCEL gesperrt, damit Pull-to-Refresh keine Pinch-Geste stiehlt.
 */
class DiagnosticFrameLayout(context: Context, attrs: AttributeSet?) : FrameLayout(context, attrs) {

    constructor(context: Context) : this(context, null)

    private var gestureHandler: ((View, MotionEvent) -> Unit)? = null
    private var multiTouchListener: ((Boolean) -> Unit)? = null
    private var refreshGestureHandler: ((MotionEvent) -> Boolean)? = null

    /** Installiert die Beobachtung hinter dem Dispatch, nicht als OnTouchListener. */
    fun setGestureTouchHandler(handler: ((View, MotionEvent) -> Unit)?) {
        gestureHandler = handler
    }

    /** Meldet den Mehrfinger-Zustand an die Refresh-Steuerung. */
    fun setMultiTouchListener(listener: ((Boolean) -> Unit)?) {
        multiTouchListener = listener
    }

    /** Fragt nach dem Child-Dispatch, ob das Parent eine Pull-Geste übernehmen darf. */
    fun setRefreshGestureHandler(handler: ((MotionEvent) -> Boolean)?) {
        refreshGestureHandler = handler
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent(
            "Container.dispatch", event, this, TouchEventFormatter.viewState(this, event)
        )
        beforeChildDispatch(event)
        val handled = super.dispatchTouchEvent(event)
        TouchDiagnostics.logEvent("Container.dispatchResult", event, this, "handled=$handled")
        afterChildDispatch(event)
        return handled
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent("Container.intercept", event, this)
        val intercepted = super.onInterceptTouchEvent(event)
        TouchDiagnostics.logEvent("Container.interceptResult", event, this, "intercepted=$intercepted")
        return intercepted
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent("Container.onTouch", event, this)
        val handled = super.onTouchEvent(event)
        TouchDiagnostics.logEvent("Container.onTouchResult", event, this, "handled=$handled")
        return handled
    }

    private fun beforeChildDispatch(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                multiTouchListener?.invoke(false)
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_POINTER_DOWN -> setMultiTouchActive(true)
            MotionEvent.ACTION_MOVE -> if (event.pointerCount > 1) setMultiTouchActive(true)
        }
    }

    private fun afterChildDispatch(event: MotionEvent) {
        if (event.actionMasked == MotionEvent.ACTION_UP ||
            event.actionMasked == MotionEvent.ACTION_CANCEL
        ) {
            setMultiTouchActive(false)
        }
        val allowRefreshParent = refreshGestureHandler?.invoke(event) == true
        if (event.actionMasked == MotionEvent.ACTION_MOVE && event.pointerCount == 1) {
            parent?.requestDisallowInterceptTouchEvent(!allowRefreshParent)
        }
        gestureHandler?.invoke(this, event)
    }

    private fun setMultiTouchActive(active: Boolean) {
        parent?.requestDisallowInterceptTouchEvent(active)
        multiTouchListener?.invoke(active)
    }
}
