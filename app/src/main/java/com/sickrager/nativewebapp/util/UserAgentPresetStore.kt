package com.sickrager.nativewebapp.util

import android.content.Context
import com.sickrager.nativewebapp.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.IOException
import kotlin.math.min

/**
 * A single user agent preset entry shown in the preset spinner of
 * WebAppSettingsActivity.
 *
 * @param label    Browser name with version, e.g. "Chrome 158".
 * @param platform Human readable platform, e.g. "Windows", "Android".
 * @param value    The full user agent string written into the custom user
 *                 agent field when the entry is selected.
 */
data class UserAgentPreset(val label: String, val platform: String, val value: String)

/**
 * Keeps the user agent presets of WebAppSettingsActivity up to date (refs
 * #140). The presets are refreshed from whatismybrowser.com's "latest user
 * agent" pages once per day while the settings screen is open. Results are
 * cached as JSON; the bundled resource arrays serve as the initial and
 * fallback source. A failed or empty refresh never clears existing presets.
 */
object UserAgentPresetStore {

    private const val PREFS_NAME = "user_agent_presets"
    private const val KEY_PRESETS = "presets_json"
    private const val KEY_UPDATED_AT = "updated_at"
    private const val MAX_AGE_MS: Long = 24L * 60 * 60 * 1000
    private const val FETCH_TIMEOUT_MS = 10_000
    private const val FETCH_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36"
    private const val SOURCE_BASE_URL =
        "https://www.whatismybrowser.com/guides/the-latest-user-agent/"

    /** Browser pages of the source, in the display order of the spinner. */
    private val BROWSER_PAGES = linkedMapOf(
        "Chrome" to "chrome",
        "Edge" to "edge",
        "Firefox" to "firefox",
        "Safari" to "safari",
        "Opera" to "opera",
        "Vivaldi" to "vivaldi",
        "Yandex Browser" to "yandex"
    )

    /** Display order of platforms within a browser group. */
    private val PLATFORM_ORDER = listOf(
        "Windows", "macOS", "Linux", "Android", "iPhone", "iPad"
    )

    /** Browser display order for presets from unknown groups. */
    private val BROWSER_ORDER = BROWSER_PAGES.keys.toList()

    /**
     * Returns the cached presets if they exist, otherwise the bundled
     * resource arrays. Never returns an empty list.
     */
    fun loadPresets(context: Context): List<UserAgentPreset> {
        readCache(context)?.let { return it }
        return bundledPresets(context)
    }

    /**
     * Refreshes the presets from the source if the cache is older than one
     * day. Runs on a background thread; the callback (if provided) is
     * invoked on the main thread only after a successful refresh with a
     * non-empty result. Any failure keeps the existing presets untouched.
     */
    fun refreshIfStale(context: Context, onRefreshed: ((List<UserAgentPreset>) -> Unit)? = null) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val age = System.currentTimeMillis() - prefs.getLong(KEY_UPDATED_AT, 0L)
        if (age in 0 until MAX_AGE_MS && prefs.contains(KEY_PRESETS)) return

        Thread {
            try {
                val presets = fetchPresets()
                if (presets.isEmpty()) return@Thread
                val arr = JSONArray()
                for (p in presets) {
                    arr.put(
                        JSONObject()
                            .put("label", p.label)
                            .put("platform", p.platform)
                            .put("value", p.value)
                    )
                }
                prefs.edit()
                    .putString(KEY_PRESETS, arr.toString())
                    .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                    .apply()
                if (onRefreshed != null) {
                    android.os.Handler(appContext.mainLooper).post { onRefreshed(presets) }
                }
            } catch (e: Exception) {
                // A failed refresh must never clear the existing presets.
                e.printStackTrace()
            }
        }.start()
    }

    /** Parses the cached JSON, or null if absent or malformed. */
    private fun readCache(context: Context): List<UserAgentPreset>? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PRESETS, null) ?: return null
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<UserAgentPreset>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    UserAgentPreset(
                        obj.getString("label"),
                        obj.getString("platform"),
                        obj.getString("value")
                    )
                )
            }
            if (result.isEmpty()) null else result
        } catch (e: JSONException) {
            null
        }
    }

    /** Reads the bundled fallback arrays, e.g. on first start or offline. */
    private fun bundledPresets(context: Context): List<UserAgentPreset> {
        val labels = context.resources.getStringArray(R.array.user_agent_preset_labels)
        val values = context.resources.getStringArray(R.array.user_agent_preset_values)
        val result = ArrayList<UserAgentPreset>(min(labels.size, values.size))
        for (i in 0 until min(labels.size, values.size)) {
            // Labels follow the pattern "Chrome 158 (Windows)".
            val open = labels[i].lastIndexOf(" (")
            val close = labels[i].lastIndexOf(')')
            if (open > 0 && close > open) {
                result.add(
                    UserAgentPreset(
                        labels[i].substring(0, open),
                        labels[i].substring(open + 2, close),
                        values[i]
                    )
                )
            } else {
                result.add(UserAgentPreset(labels[i], "", values[i]))
            }
        }
        return sort(result)
    }

    /** Fetches and parses all browser pages of the source. */
    private fun fetchPresets(): List<UserAgentPreset> {
        val result = ArrayList<UserAgentPreset>()
        for ((browser, slug) in BROWSER_PAGES) {
            try {
                val doc: Document = Jsoup.connect(SOURCE_BASE_URL + slug)
                    .userAgent(FETCH_UA)
                    .timeout(FETCH_TIMEOUT_MS)
                    .get()
                result.addAll(parsePage(browser, doc))
            } catch (e: IOException) {
                // Single browser pages may fail; the others still refresh.
                e.printStackTrace()
            }
        }
        return sort(result)
    }

    /**
     * Extracts the user agent strings of a browser page. Each platform
     * section is introduced by a heading like "Latest Chrome on Windows 10
     * User Agents"; the user agents follow as list items starting with
     * "Mozilla/5.0".
     */
    internal fun parsePage(browser: String, doc: Document): List<UserAgentPreset> {
        val result = ArrayList<UserAgentPreset>()
        var platform = ""
        for (element: Element in doc.select("h2, li")) {
            if (element.tagName() == "h2") {
                platform = platformFromHeading(element.text())
            } else if (platform.isNotEmpty() && element.text().startsWith("Mozilla/5.0")) {
                val value = element.text()
                val label = browserLabel(browser, value) ?: continue
                result.add(UserAgentPreset(label, platform, value))
            }
        }
        return result
    }

    /** "Latest Chrome on Windows 10 User Agents" -> "Windows". */
    internal fun platformFromHeading(heading: String): String {
        val onIndex = heading.indexOf(" on ")
        val uaIndex = heading.indexOf(" User Agents")
        if (onIndex < 0 || uaIndex <= onIndex) return ""
        var platform = heading.substring(onIndex + 4, uaIndex).trim()
        if (platform.startsWith("Windows")) platform = "Windows"
        return platform
    }

    /** Builds the display label, e.g. "Edge 159". */
    internal fun browserLabel(browser: String, value: String): String? {
        val versionToken = versionTokenOf(value) ?: return null
        return "$browser $versionToken"
    }

    /** Extracts the relevant version token of a user agent string. */
    internal fun versionTokenOf(value: String): String? {
        for (token in listOf(
            "YaBrowser/", "Vivaldi/", "OPR/", "Edg/", "Firefox/", "Version/", "Chrome/"
        )) {
            val i = value.indexOf(token)
            if (i >= 0) {
                val rest = value.substring(i + token.length)
                val version = rest.takeWhile { it.isDigit() || it == '.' }
                    .substringBefore('.')
                if (version.isNotEmpty()) return version
            }
        }
        return null
    }

    /** Groups by browser, then by platform, both in display order. */
    internal fun sort(presets: List<UserAgentPreset>): List<UserAgentPreset> {
        // Deduplicate by the visible key (label + platform): the source lists
        // several UA variants of the same browser major version per platform,
        // and headings like "Windows 10" and "Windows 11" both normalise to
        // "Windows". Otherwise the spinner shows visually identical entries
        // (fixes #269). Identical values are filtered across keys as well;
        // the first occurrence (source page order) wins.
        val byDisplayKey = LinkedHashMap<String, UserAgentPreset>()
        val seenValues = HashSet<String>()
        for (preset in presets) {
            val displayKey = preset.label + "|" + preset.platform
            if (byDisplayKey.containsKey(displayKey)) continue
            if (!seenValues.add(preset.value)) continue
            byDisplayKey[displayKey] = preset
        }
        return byDisplayKey.values
            .sortedWith(
                compareBy(
                    { browserRank(it.label.substringBeforeLast(' ')) },
                    { it.label.substringBeforeLast(' ') },
                    { platformRank(it.platform) },
                    { it.platform },
                    { it.label }
                )
            )
    }

    private fun browserRank(labelBrowser: String): Int {
        val i = BROWSER_ORDER.indexOf(labelBrowser)
        return if (i >= 0) i else BROWSER_ORDER.size
    }

    private fun platformRank(platform: String): Int {
        val i = PLATFORM_ORDER.indexOf(platform)
        return if (i >= 0) i else PLATFORM_ORDER.size
    }
}
