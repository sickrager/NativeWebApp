package com.sickrager.nativewebapp.util

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Optional, timestamped diagnostic log for field debugging (refs #196).
 *
 * Disabled by default; toggled on the About page. While enabled, important app
 * events (data manager saves/loads, swipe deletions, add-dialog results, favicon
 * fetch paths) are appended to a bounded file that can be shared from the About
 * page like the crash log. Logging must never break the app, so every write is
 * guarded and the file is capped to roughly the last MAX_LOG_BYTES.
 */
object DiagnosticLog {
    const val DIAGNOSTIC_LOG_FILE = "diagnostic_log.txt"
    const val MAX_LOG_BYTES = 64 * 1024L
    private const val PREF_ENABLED = "diagnosticLogEnabled"
    // Same preferences file the DataManager uses for general info (see
    // DataManager.GENERAL_INFO); kept as a literal to avoid widening visibility.
    private const val GENERAL_INFO_PREFS = "com.sickrager.nativewebapp.GENERAL_INFO"

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(PREF_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(PREF_ENABLED, enabled).apply()
        if (enabled) i("DiagnosticLog", "Diagnose-Protokoll aktiviert")
    }

    fun logFile(context: Context): File = File(context.filesDir, DIAGNOSTIC_LOG_FILE)

    /** Appends one timestamped entry; silently drops everything while disabled. */
    fun i(tag: String, message: String) {
        val context = App.getAppContext() ?: return
        if (!isEnabled(context)) return
        try {
            val file = logFile(context)
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            file.appendText(timestamp + " I/" + tag + ": " + message)
            file.appendText(System.lineSeparator())
            if (file.length() > MAX_LOG_BYTES) {
                val content = file.readText()
                file.writeText(content.takeLast(MAX_LOG_BYTES.toInt()))
            }
        } catch (ignored: Exception) {
            // Logging must never break the app.
        }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(GENERAL_INFO_PREFS, Context.MODE_PRIVATE)
}
