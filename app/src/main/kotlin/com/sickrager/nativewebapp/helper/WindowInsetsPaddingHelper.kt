package com.sickrager.nativewebapp.helper

/**
 * Padding-Entscheidung aus applyWindowInsets der WebViewActivity (refs #249,
 * Teil 3). Die Klasse ist bewusst frei von Android-Abhängigkeiten, damit die
 * Entscheidung hermetisch per JVM-Test prüfbar ist; das Abholen der Insets
 * und das Setzen des Paddings bleibt in der Activity.
 */
object WindowInsetsPaddingHelper {

    /** Unveränderliche Inset-Werte, entkoppelt die Logik von androidx.core. */
    data class Insets(val left: Int, val top: Int, val right: Int, val bottom: Int)

    /** Ergebnis-Padding für die Content-View. */
    data class Padding(val left: Int, val top: Int, val right: Int, val bottom: Int)

    /**
     * Berechnet das Padding verhaltensneutral zum bisherigen Listener: Bei
     * sichtbaren Systemleisten werden deren Insets übernommen und die untere
     * Kante mit dem IME-Inset maximiert, damit die Tastatur keine Eingaben
     * verdeckt. Ohne Leisten (Fullscreen) entfallen die Werte an Seiten und
     * Kopf, das IME-Inset bleibt erhalten (resolves #129).
     */
    fun resolve(showBars: Boolean, bars: Insets, ime: Insets): Padding =
        if (showBars) {
            Padding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
        } else {
            Padding(0, 0, 0, ime.bottom)
        }

    /** Native verarbeitete Inset-Typen, die an die WebView genullt werden. */
    fun handledTypeMask(showBars: Boolean, systemBarsMask: Int, imeMask: Int): Int =
        if (showBars) systemBarsMask or imeMask else imeMask
}
