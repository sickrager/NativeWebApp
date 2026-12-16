package com.sickrager.nativewebapp.util

import android.os.Bundle
import androidx.webkit.WebViewAssetLoader

/**
 * Persistiert die aktuelle URL einer Web-App-Sitzung im Instance-State und
 * stellt sie nach einem Prozesstod wieder her (resolves #247).
 *
 * Der vom System verwaltete Bundle ueberlebt den Prozesstod einer in den
 * Hintergrund gedraengten Web-App und wird beim Neustart der Activity wieder
 * zugestellt; die Sitzung setzt sich daher an der letzten Position fort. Ein
 * Kaltstart ohne Instance-State laedt unverändert die Basisadresse.
 *
 * Interne URLs (die in die WebView eingebettete Fehlerseite, about:blank)
 * werden nicht gespeichert und nicht wiederhergestellt; nach einem Absturz
 * der Zielseite laedt die Wiederherstellung stattdessen die Basisadresse.
 */
object SessionRestore {
    private const val KEY_PREFIX = "nativewebapp.session.url."

    // URLs der eingebetteten Fehlerseite tragen die WebViewAssetLoader-Domain;
    // private val statt const val, da der Wert aus einer Bibliothekskonstante
    // konkateniert wird (Regel 35: const verlangt Kompilierzeitkonstante).
    private val ASSET_PREFIX = "https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/"

    /** Speichert die URL, wenn sie wiederherstellbar ist. */
    fun save(outState: Bundle, webAppID: Int, url: String?) {
        if (url != null && isRestorable(url)) {
            outState.putString(KEY_PREFIX + webAppID, url)
        }
    }

    /**
     * Liefert die gespeicherte Sitzungs-URL oder null (Kaltstart, fehlender
     * oder nicht wiederherstellbarer Zustand). Ein fremder webAppID-Anteil im
     * Bundle wird nie zurueckgegeben (Schluessel-Isolation je Web-App).
     */
    fun restoreUrl(savedInstanceState: Bundle?, webAppID: Int): String? {
        val saved = savedInstanceState?.getString(KEY_PREFIX + webAppID) ?: return null
        return if (isRestorable(saved)) saved else null
    }

    /**
     * Wiederherstellbar sind nur echte Ziele (http/https/file, Fragment bleibt
     * erhalten), nicht jedoch interne Fehlerseiten-URLs oder about:blank.
     */
    fun isRestorable(url: String): Boolean =
        (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("file:")) &&
            !url.startsWith(ASSET_PREFIX)
}
