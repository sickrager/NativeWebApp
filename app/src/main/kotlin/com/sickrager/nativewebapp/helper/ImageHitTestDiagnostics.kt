package com.sickrager.nativewebapp.helper

import android.webkit.WebView
import com.sickrager.nativewebapp.util.DiagnosticLog

/** Protokolliert die tatsächlichen HitTestResult-Daten aus #389. */
object ImageHitTestDiagnostics {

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
        return imageUrl
    }
}
