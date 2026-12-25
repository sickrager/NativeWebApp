package com.sickrager.nativewebapp.helper

import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Verarbeitet SystemBars und IME nativ als Padding (refs #390).
 * Für die verarbeiteten Typen werden die Inset-Werte mit Insets.NONE statt
 * CONSUMED an die WebView weitergegeben. So verhindert die App doppeltes
 * Padding und Ghost-Padding, ohne Aktualisierungsbenachrichtigungen zu blockieren.
 */
object WebViewInsetsHelper {

    fun apply(content: View, showBars: Boolean) {
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val systemBarsMask = WindowInsetsCompat.Type.systemBars()
            val imeMask = WindowInsetsCompat.Type.ime()
            val bars = insets.getInsets(systemBarsMask)
            val ime = insets.getInsets(imeMask)
            val padding = WindowInsetsPaddingHelper.resolve(
                showBars,
                WindowInsetsPaddingHelper.Insets(bars.left, bars.top, bars.right, bars.bottom),
                WindowInsetsPaddingHelper.Insets(ime.left, ime.top, ime.right, ime.bottom)
            )
            val handledTypes = WindowInsetsPaddingHelper.handledTypeMask(
                showBars,
                systemBarsMask,
                imeMask
            )
            WebViewViewportDiagnostics.logInsets("before", view, insets, padding, handledTypes)
            view.setPadding(padding.left, padding.top, padding.right, padding.bottom)
            val dispatched = WindowInsetsCompat.Builder(insets)
                .setInsets(handledTypes, Insets.NONE)
                .build()
            WebViewViewportDiagnostics.logInsets("after", view, dispatched, padding, handledTypes)
            dispatched
        }
    }
}
