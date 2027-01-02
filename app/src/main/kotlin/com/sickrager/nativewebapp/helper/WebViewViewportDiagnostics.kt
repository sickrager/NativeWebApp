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
            var root = document.documentElement;
            var body = document.body;
            var meta = document.querySelector('meta[name="viewport"]');
            var rootStyle = window.getComputedStyle(root);
            var bodyStyle = body ? window.getComputedStyle(body) : null;
            var rootRect = root.getBoundingClientRect();
            var bodyRect = body ? body.getBoundingClientRect() : null;
            return JSON.stringify({
                innerWidth: window.innerWidth,
                innerHeight: window.innerHeight,
                outerWidth: window.outerWidth,
                outerHeight: window.outerHeight,
                clientWidth: root.clientWidth,
                scrollWidth: root.scrollWidth,
                viewportWidth: viewport ? viewport.width : null,
                viewportHeight: viewport ? viewport.height : null,
                viewportScale: viewport ? viewport.scale : null,
                viewportOffsetLeft: viewport ? viewport.offsetLeft : null,
                viewportOffsetTop: viewport ? viewport.offsetTop : null,
                viewportPageLeft: viewport ? viewport.pageLeft : null,
                viewportPageTop: viewport ? viewport.pageTop : null,
                devicePixelRatio: window.devicePixelRatio,
                visibilityState: document.visibilityState,
                metaViewport: meta ? meta.getAttribute('content') : null,
                rootFontSize: rootStyle.fontSize,
                bodyFontSize: bodyStyle ? bodyStyle.fontSize : null,
                rootZoom: rootStyle.zoom,
                bodyZoom: bodyStyle ? bodyStyle.zoom : null,
                rootTextSizeAdjust: rootStyle.textSizeAdjust || rootStyle.webkitTextSizeAdjust,
                bodyTextSizeAdjust: bodyStyle ? bodyStyle.textSizeAdjust || bodyStyle.webkitTextSizeAdjust : null,
                rootTransform: rootStyle.transform,
                bodyTransform: bodyStyle ? bodyStyle.transform : null,
                rootRectWidth: rootRect.width,
                bodyRectWidth: bodyRect ? bodyRect.width : null,
                bodyScrollWidth: body ? body.scrollWidth : null,
                rootInlineStyle: root.getAttribute('style'),
                bodyInlineStyle: body ? body.getAttribute('style') : null,
                screenWidth: window.screen.width,
                screenHeight: window.screen.height,
                orientation: window.screen.orientation ? window.screen.orientation.type : null
            });
        })();
    """

    fun logLifecycle(stage: String, activity: Activity?, webView: WebView) {
        if (activity == null) return
        if (!DiagnosticLog.isEnabled(activity)) return
        val metrics = activity.resources.displayMetrics
        DiagnosticLog.i(
            TAG,
            "$stage native width=${webView.width} height=${webView.height} " +
                "textZoom=${webView.settings.textZoom} density=${metrics.density} " +
                "fontScale=${activity.resources.configuration.fontScale} " +
                "viewScaleX=${webView.scaleX} viewScaleY=${webView.scaleY} " +
                "overview=${webView.settings.loadWithOverviewMode} " +
                "wideViewport=${webView.settings.useWideViewPort}"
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
