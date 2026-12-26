package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.webkit.WebView
import com.sickrager.nativewebapp.util.DiagnosticLog
import java.util.WeakHashMap

/** Protokolliert HitTest- und DOM-Daten aus #389, ohne das Menüverhalten zu ändern. */
object ImageHitTestDiagnostics {

    private data class TouchPoint(
        val x: Float,
        val y: Float,
        val downTime: Long,
        val pointers: Int,
        var downDom: String? = null,
        var downCaptureRequested: Boolean = false,
        var menuOpened: Boolean = false,
        var downDomLogged: Boolean = false
    )

    private val lastTouchPoints = WeakHashMap<WebView, TouchPoint>()

    /** Speichert den Gestenbeginn und puffert bei aktivierter Diagnose die frühe DOM-Messung. */
    @Synchronized
    fun recordTouch(webView: WebView, event: MotionEvent) {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return
        val point = TouchPoint(
            x = event.x - webView.paddingLeft,
            y = event.y - webView.paddingTop,
            downTime = event.downTime,
            pointers = event.pointerCount
        )
        point.downCaptureRequested = DiagnosticLog.isEnabled(webView.context)
        lastTouchPoints[webView] = point
        if (point.downCaptureRequested) captureDomAtTouchDown(webView, point)
    }

    private fun captureDomAtTouchDown(webView: WebView, point: TouchPoint) {
        val density = webView.resources.displayMetrics.density
        val script = ImageDomDiagnostics.buildScript(point.x, point.y, density)
        webView.evaluateJavascript(script) { result ->
            point.downDom = result ?: "null"
            if (point.menuOpened) logDownDom(point)
        }
    }

    private fun logDownDom(point: TouchPoint) {
        if (point.downDomLogged) return
        val dom = point.downDom ?: return
        DiagnosticLog.i("Bildmenü", "domDown down=${point.downTime} dom=$dom")
        point.downDomLogged = true
    }

    fun imageUrl(webView: WebView): String? {
        val hitResult = webView.hitTestResult
        val imageUrl = ImageHitTestHelper.imageUrl(
            hitResult?.type,
            hitResult?.extra,
            WebView.HitTestResult.IMAGE_TYPE,
            WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE
        )
        DiagnosticLog.i(
            "Bildmenü",
            "type=${hitResult?.type} extra=${hitResult?.extra} saveVisible=${imageUrl != null}"
        )
        logDomHit(webView)
        return imageUrl
    }

    private fun logDomHit(webView: WebView) {
        if (!DiagnosticLog.isEnabled(webView.context)) return
        val point = consumeTouchPoint(webView)
        if (point == null) {
            DiagnosticLog.i("Bildmenü", "dom=unavailable reason=noTouchDown")
            return
        }
        val density = webView.resources.displayMetrics.density
        DiagnosticLog.i(
            "Bildmenü",
            "domNative down=${point.downTime} x=${point.x} y=${point.y} " +
                "pointers=${point.pointers} density=$density " +
                "view=${webView.width}x${webView.height} " +
                "padding=${webView.paddingLeft},${webView.paddingTop}"
        )
        point.menuOpened = true
        when {
            !point.downCaptureRequested -> DiagnosticLog.i(
                "Bildmenü",
                "domDown down=${point.downTime} dom=unavailable reason=diagnosticsDisabledAtDown"
            )
            point.downDom == null -> DiagnosticLog.i(
                "Bildmenü",
                "domDown down=${point.downTime} dom=pending"
            )
            else -> logDownDom(point)
        }
        val script = ImageDomDiagnostics.buildScript(point.x, point.y, density)
        webView.evaluateJavascript(script) { result ->
            DiagnosticLog.i("Bildmenü", "dom=${result ?: "null"}")
        }
    }

    @Synchronized
    private fun consumeTouchPoint(webView: WebView): TouchPoint? = lastTouchPoints.remove(webView)
}
