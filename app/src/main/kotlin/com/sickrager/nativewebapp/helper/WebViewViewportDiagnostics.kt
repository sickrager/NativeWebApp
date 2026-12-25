package com.sickrager.nativewebapp.helper

import android.app.Activity
import android.view.View
import android.webkit.WebView
import androidx.core.view.WindowInsetsCompat
import com.sickrager.nativewebapp.util.DiagnosticLog

/** Messwerte für den Viewport-Fehler nach App-Wechseln (refs #390). */
object WebViewViewportDiagnostics {

    private const val TAG = "Viewport"
    private const val SNAPSHOT_SCRIPT = """
        (function() {
            var viewport = window.visualViewport;
            return JSON.stringify({
                innerWidth: window.innerWidth,
                innerHeight: window.innerHeight,
                clientWidth: document.documentElement.clientWidth,
                viewportWidth: viewport ? viewport.width : null,
                viewportHeight: viewport ? viewport.height : null,
                viewportScale: viewport ? viewport.scale : null,
                devicePixelRatio: window.devicePixelRatio
            });
        })();
    """

    fun logLifecycle(stage: String, activity: Activity, webView: WebView) {
        if (!DiagnosticLog.isEnabled(activity)) return
        val metrics = activity.resources.displayMetrics
        DiagnosticLog.i(
            TAG,
            "$stage native width=${webView.width} height=${webView.height} " +
                "textZoom=${webView.settings.textZoom} density=${metrics.density} " +
                "fontScale=${activity.resources.configuration.fontScale}"
        )
        webView.evaluateJavascript(SNAPSHOT_SCRIPT) { result ->
            DiagnosticLog.i(TAG, "$stage js=$result")
        }
    }

    fun logInsets(
        stage: String,
        view: View,
        insets: WindowInsetsCompat,
        padding: WindowInsetsPaddingHelper.Padding,
        handledTypes: Int
    ) {
        if (!DiagnosticLog.isEnabled(view.context)) return
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
        DiagnosticLog.i(
            TAG,
            "$stage insets width=${view.width} height=${view.height} " +
                "bars=$bars ime=$ime padding=$padding handledTypes=$handledTypes"
        )
    }

    fun logScale(view: WebView, oldScale: Float, newScale: Float) {
        if (!DiagnosticLog.isEnabled(view.context)) return
        DiagnosticLog.i(TAG, "scale old=$oldScale new=$newScale")
    }
}
