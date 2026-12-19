package com.sickrager.nativewebapp.helper

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.webkit.WebView

/**
 * Beobachtende WebView für die Gestenkette (refs #339).
 *
 * Die Klasse verändert keine WebView-Einstellungen und kein Touch-Ergebnis.
 * Sie macht lediglich Dispatch, Interception und die WebView-eigene
 * Touch-Behandlung als eigene Messstationen sichtbar.
 */
class DiagnosticWebView(context: Context, attrs: AttributeSet?) : WebView(context, attrs) {

    constructor(context: Context) : this(context, null)

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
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
