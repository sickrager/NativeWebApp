package com.sickrager.nativewebapp.helper

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.webkit.WebView

/**
 * WebView mit stabiler Touch-Dispatch-Station (refs #339, #343).
 *
 * Die diagnostischen Messstationen bleiben erhalten. Der fachliche Gesten-
 * Listener und externe OnTouchListener werden über TouchDispatchCoordinator
 * verbunden. Ein externer Listener-Wechsel entfernt die Gestenstation nicht.
 */
class DiagnosticWebView(context: Context, attrs: AttributeSet?) : WebView(context, attrs) {

    constructor(context: Context) : this(context, null)

    private lateinit var touchDispatcher: TouchDispatchCoordinator<MotionEvent>

    init {
        initializeTouchDispatcher()
    }

    /**
     * Die Handler behalten ihre bisherige Klick-Konsumierung. Ein zusätzliches
     * performClick an dieser reinen Dispatch-Station würde dieses Verhalten ändern.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun initializeTouchDispatcher() {
        touchDispatcher = TouchDispatchCoordinator()
        super.setOnTouchListener(
            View.OnTouchListener { _, event -> touchDispatcher.dispatch(event) }
        )
    }

    /** Setzt den persistenten fachlichen Handler, unabhängig von externen Listenern. */
    fun setGestureTouchListener(listener: View.OnTouchListener?) {
        val handler = listener?.let { persistent ->
            { event: MotionEvent -> persistent.onTouch(this, event) }
        }
        touchDispatcher.setPersistentHandler(handler)
    }

    /** Externe Listener ersetzen nur ihren eigenen Anteil am stabilen Dispatcher. */
    override fun setOnTouchListener(listener: View.OnTouchListener?) {
        if (!this::touchDispatcher.isInitialized) {
            super.setOnTouchListener(listener)
            return
        }
        TouchDiagnostics.logMarker(
            "Listener.external",
            "none",
            TouchEventFormatter.ownerId(this),
            "present=${listener != null} class=${listener?.javaClass?.name ?: "none"}"
        )
        val handler = listener?.let { external ->
            { event: MotionEvent -> external.onTouch(this, event) }
        }
        touchDispatcher.setExternalHandler(handler)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        ImageHitTestDiagnostics.recordTouch(this, event)
        TouchDiagnostics.logEvent(
            "WebView.dispatch", event, this, TouchEventFormatter.viewState(this, event)
        )
        val handled = super.dispatchTouchEvent(event)
        TouchDiagnostics.logEvent("WebView.dispatchResult", event, this, "handled=$handled")
        return handled
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent("WebView.intercept", event, this)
        val intercepted = super.onInterceptTouchEvent(event)
        TouchDiagnostics.logEvent("WebView.interceptResult", event, this, "intercepted=$intercepted")
        return intercepted
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent("WebView.onTouch", event, this)
        val handled = super.onTouchEvent(event)
        TouchDiagnostics.logEvent("WebView.onTouchResult", event, this, "handled=$handled")
        return handled
    }
}
