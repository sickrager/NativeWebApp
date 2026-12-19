package com.sickrager.nativewebapp.helper

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

/**
 * Beobachtender Container für die Gestenkette (refs #339).
 *
 * Jeder Override ruft genau einmal die Superimplementierung auf und gibt deren
 * Ergebnis unverändert zurück. Der Zweikonstruktor entspricht der bisherigen
 * XML-Inflation einschließlich des bisherigen Standardstils.
 */
class DiagnosticFrameLayout(context: Context, attrs: AttributeSet?) : FrameLayout(context, attrs) {

    constructor(context: Context) : this(context, null)

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        TouchDiagnostics.logEvent(
            "Container.dispatch", event, this, TouchEventFormatter.viewState(this, event)
        )
        val handled = super.dispatchTouchEvent(event)
        TouchDiagnostics.logEvent("Container.dispatchResult", event, this, "handled=$handled")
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
}
