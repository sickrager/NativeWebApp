package com.sickrager.nativewebapp.helper

import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.webkit.WebView
import com.sickrager.nativewebapp.util.DiagnosticLog
import java.util.WeakHashMap

/** Protokolliert HitTest- und DOM-Daten und löst den begrenzten Bild-Fallback aus #389 aus. */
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
        logHit(hitResult, imageUrl)
        logDomHit(webView)
        return imageUrl
    }

    /** Löst bei UNKNOWN_TYPE einmalig eine geometrisch passende DOM-Bild-URL auf. */
    fun resolveImageUrl(webView: WebView, callback: (String?) -> Unit) {
        val hitResult = webView.hitTestResult
        if (hitResult?.type != WebView.HitTestResult.UNKNOWN_TYPE) {
            callback(imageUrl(webView))
            return
        }
        logHit(hitResult, null)
        val point = consumeTouchPoint(webView)
        when {
            point == null -> {
                DiagnosticLog.i("Bildmenü", "dom=unavailable reason=noTouchDown")
                callback(null)
            }
            webView.settings.javaScriptEnabled != true -> {
                DiagnosticLog.i("Bildmenü", "fallback reason=javascriptDisabled")
                callback(null)
            }
            else -> evaluateDomFallback(webView, point, callback)
        }
    }

    private fun evaluateDomFallback(webView: WebView, point: TouchPoint, callback: (String?) -> Unit) {
        val handler = Handler(Looper.getMainLooper())
        var completed = false
        val timeout = Runnable {
            if (!completed) {
                completed = true
                DiagnosticLog.i("Bildmenü", "fallback reason=timeout")
                callback(null)
            }
        }
        handler.postDelayed(timeout, DOM_FALLBACK_TIMEOUT_MS)
        try {
            logDomHit(webView, point) { result ->
                if (!completed) {
                    completed = true
                    handler.removeCallbacks(timeout)
                    val domImageUrl = ImageHitTestHelper.domImageUrl(result)
                    DiagnosticLog.i(
                        "Bildmenü",
                        "fallback source=dom saveVisible=${domImageUrl != null} imageUrl=$domImageUrl"
                    )
                    callback(domImageUrl)
                }
            }
        } catch (_: IllegalStateException) {
            if (!completed) {
                completed = true
                handler.removeCallbacks(timeout)
                DiagnosticLog.i("Bildmenü", "fallback reason=evaluationError")
                callback(null)
            }
        }
    }

    private fun logHit(hitResult: WebView.HitTestResult?, imageUrl: String?) {
        DiagnosticLog.i(
            "Bildmenü",
            "type=${hitResult?.type} extra=${hitResult?.extra} saveVisible=${imageUrl != null}"
        )
    }

    private fun logDomHit(webView: WebView) {
        if (!DiagnosticLog.isEnabled(webView.context)) return
        val point = consumeTouchPoint(webView)
        if (point == null) {
            DiagnosticLog.i("Bildmenü", "dom=unavailable reason=noTouchDown")
            return
        }
        logDomHit(webView, point, null)
    }

    private fun logDomHit(webView: WebView, point: TouchPoint, onResult: ((String?) -> Unit)?) {
        val diagnosticsEnabled = DiagnosticLog.isEnabled(webView.context)
        val density = webView.resources.displayMetrics.density
        if (diagnosticsEnabled) {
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
        }
        val script = ImageDomDiagnostics.buildScript(point.x, point.y, density)
        webView.evaluateJavascript(script) { result ->
            if (diagnosticsEnabled) DiagnosticLog.i("Bildmenü", "dom=${result ?: "null"}")
            onResult?.invoke(result)
        }
    }

    @Synchronized
    private fun consumeTouchPoint(webView: WebView): TouchPoint? = lastTouchPoints.remove(webView)

    private companion object {
        const val DOM_FALLBACK_TIMEOUT_MS = 1000L
    }
}
