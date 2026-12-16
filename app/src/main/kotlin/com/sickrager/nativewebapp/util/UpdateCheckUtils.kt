package com.sickrager.nativewebapp.util

import android.content.Context
import com.sickrager.nativewebapp.BuildConfig
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

/**
 * Discreet in-app update check (resolves #248).
 *
 * On About page visits, at most once per day, a single GET request is sent to
 * the public GitHub "latest release" endpoint. The returned tag is compared
 * with BuildConfig.VERSION_NAME; if a newer version exists, the About page
 * shows a hint entry. No background service, no extra permission, no data
 * beyond the public GET request is sent. Offline and error cases are handled
 * silently (optional diagnostic log).
 */
object UpdateCheckUtils {
    private const val RELEASES_LATEST_URL = "https://api.github.com/repos/sickrager/NativeWebApp/releases/latest"
    private const val PREF_LAST_CHECK = "updateCheckLastRun"
    private const val PREF_LATEST_TAG = "updateCheckLatestTag"
    private const val PREF_ETAG = "updateCheckEtag"
    private const val CHECK_INTERVAL_MS = TimeUnit.DAYS.toMillis(1)

    /**
     * True if the last successful check is older than one day (or never ran).
     * The About page only requests a check when this returns true.
     */
    fun shouldCheck(context: Context): Boolean {
        val last = prefs(context).getLong(PREF_LAST_CHECK, 0L)
        return System.currentTimeMillis() - last >= CHECK_INTERVAL_MS
    }

    /**
     * Pure semver-style comparison of a release tag (optionally prefixed with
     * "v") against the running version, e.g. isVersionNewer("v1.15.1", "1.15.0")
     * is true. Non-numeric suffixes (e.g. "-rc.1", "-beta.2") are ignored for
     * the comparison, and a tag without any numeric prefix never counts as newer.
     */
    fun isVersionNewer(latest: String, current: String): Boolean {
        val latestParts = numericParts(latest) ?: return false
        val currentParts = numericParts(current) ?: return false
        for (i in 0 until maxOf(latestParts.size, currentParts.size)) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun numericParts(version: String): List<Int>? {
        val cleaned = version.trim().removePrefix("v").removePrefix("V")
        val numbers = Regex("^\\d+(\\.\\d+)*").find(cleaned)?.value ?: return null
        return numbers.split(".").map { it.toInt() }
    }

    /**
     * Runs the update check on a background thread and reports the latest
     * release tag via [onResult] on the calling (main) thread. Reports null
     * when the check fails, the device is offline, or the current version is
     * up to date. Never throws.
     */
    fun checkForUpdateAsync(context: Context, onResult: (String?) -> Unit) {
        val appContext = context.applicationContext
        Thread {
            val result = try {
                checkBlocking(appContext)
            } catch (e: Exception) {
                DiagnosticLog.i("UpdateCheck", "Update-Prüfung fehlgeschlagen: " + e.javaClass.simpleName)
                null
            }
            android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(result) }
        }.start()
    }

    /** Blocking network call; must not run on the main thread. Returns the newer tag or null. */
    private fun checkBlocking(context: Context): String? {
        val prefs = prefs(context)
        val etag = prefs.getString(PREF_ETAG, null)
        val connection = URL(RELEASES_LATEST_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = true
            if (etag != null) connection.setRequestProperty("If-None-Match", etag)
            connection.setRequestProperty("Accept", "application/vnd.github+json")

            val tag = when (connection.responseCode) {
                HttpURLConnection.HTTP_NOT_MODIFIED -> {
                    prefs.edit().putLong(PREF_LAST_CHECK, System.currentTimeMillis()).apply()
                    prefs.getString(PREF_LATEST_TAG, null)
                }
                in 200..299 -> {
                    val newEtag = connection.getHeaderField("ETag")
                    connection.inputStream.bufferedReader().use { reader: BufferedReader ->
                        readTag(reader)
                    }?.also { latestTag ->
                        prefs.edit()
                            .putString(PREF_LATEST_TAG, latestTag)
                            .putLong(PREF_LAST_CHECK, System.currentTimeMillis())
                            .apply()
                        if (newEtag != null) prefs.edit().putString(PREF_ETAG, newEtag).apply()
                    }
                }
                else -> null
            }
            return if (tag != null && isVersionNewer(tag, BuildConfig.VERSION_NAME)) tag else null
        } finally {
            connection.disconnect()
        }
    }

    /** Extracts "tag_name" from the releases/latest JSON without a JSON dependency. */
    private fun readTag(reader: BufferedReader): String? {
        val json = reader.readText()
        val match = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(json) ?: return null
        return match.groupValues[1]
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences("com.sickrager.nativewebapp.GENERAL_INFO", Context.MODE_PRIVATE)
}

// CI rerun after a transient build failure (rule 18).
