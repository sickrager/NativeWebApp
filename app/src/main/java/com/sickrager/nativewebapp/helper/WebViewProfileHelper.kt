package com.sickrager.nativewebapp.helper

import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.webkit.Profile
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.sickrager.nativewebapp.model.WebApp

/**
 * Assigns one androidx.webkit Profile per web app (refs #246).
 *
 * A profile isolates the cookie jar, web storage, geolocation permissions,
 * service workers and the HTTP cache of one web app from all other web apps.
 * When webapp.isUseIsolatedProfile is false, no profile operation is attempted and the
 * WebView remains on the default profile (refs #360/#372).
 * The profile must be assigned BEFORE every other WebView operation except
 * attaching it to the view hierarchy (the AndroidX Profile API does not allow
 * reassigning a profile afterwards).
 *
 * Runtime guard: MULTI_PROFILE requires a multi-process WebView provider. If
 * the feature is not supported, the web view stays on the default profile and
 * the isolation degrades to the previous behavior; the fallback is logged.
 */
object WebViewProfileHelper {

    private const val TAG = "WVPROFILE"
    const val PROFILE_NAME_PREFIX = "webapp_"

    /**
     * Deterministic profile name for a web app. Extracted as a pure function
     * so the naming scheme is unit-testable and stable across restarts.
     */
    @JvmStatic
    fun profileNameFor(webapp: WebApp): String = PROFILE_NAME_PREFIX + webapp.ID

    /**
     * Assigns the web app's profile to the given WebView. Must be called on
     * the UI thread before every other WebView operation except attaching the
     * view to the hierarchy. Returns the assigned profile or null if the
     * device WebView does not support MULTI_PROFILE, isolation is disabled, or the assignment fails.
     */
    @JvmStatic
    fun assignProfile(webView: WebView, webapp: WebApp): Profile? {
        if (!webapp.isUseIsolatedProfile) {
            Log.i(TAG, webapp.title + " runs on the default profile (sandbox disabled, refs #360/#372)")
            return null
        }
        return assignIsolatedProfile(webView, webapp)
    }

    private fun assignIsolatedProfile(webView: WebView, webapp: WebApp): Profile? {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            Log.w(
                TAG,
                "MULTI_PROFILE not supported by the WebView provider; " +
                    webapp.title + " runs on the default profile"
            )
            return null
        }
        // WebViewCompat.setProfile takes the profile NAME (webkit 1.14.0); the
        // profile object itself is created by ProfileStore.getOrCreateProfile.
        val profileName = profileNameFor(webapp)
        return try {
            val store = ProfileStore.getInstance()
            store.getOrCreateProfile(profileName)
            WebViewCompat.setProfile(webView, profileName)
            store.getProfile(profileName)
        } catch (e: IllegalStateException) {
            logProfileFailure("assign the profile for " + webapp.title, e)
            null
        } catch (e: IllegalArgumentException) {
            logProfileFailure("assign the profile for " + webapp.title, e)
            null
        } catch (e: UnsupportedOperationException) {
            logProfileFailure("assign the profile for " + webapp.title, e)
            null
        }
    }

    /**
     * Cookie manager of the profile actually assigned to the WebView, or the
     * global manager when profiles are unavailable or the lookup fails. Cookie
     * acceptance and authenticated downloads must use this manager, otherwise
     * they would read or change the default profile instead of the web app's
     * own profile. WebViewCompat.getProfile returns the default profile when none was assigned,
     * so this also selects the correct manager when isolation is disabled.
     */
    @JvmStatic
    fun cookieManagerFor(webView: WebView?): CookieManager {
        if (webView == null || !WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            return CookieManager.getInstance()
        }
        return try {
            WebViewCompat.getProfile(webView).cookieManager
        } catch (e: IllegalStateException) {
            logProfileFailure("obtain the profile cookie manager", e)
            CookieManager.getInstance()
        } catch (e: UnsupportedOperationException) {
            logProfileFailure("obtain the profile cookie manager", e)
            CookieManager.getInstance()
        }
    }

    /**
     * Deletes the web app's profile data (cookies, web storage, cache).
     * Silently ignored when profiles are unavailable or deletion fails; the
     * profile must not be in use by a live WebView at that moment (refs #246).
     */
    @JvmStatic
    fun deleteProfile(webapp: WebApp) {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) return
        try {
            val name = profileNameFor(webapp)
            val store = ProfileStore.getInstance()
            if (store.getProfile(name) != null) {
                store.deleteProfile(name)
            }
        } catch (e: IllegalStateException) {
            logProfileFailure("delete the profile of " + webapp.title, e)
        } catch (e: IllegalArgumentException) {
            logProfileFailure("delete the profile of " + webapp.title, e)
        } catch (e: UnsupportedOperationException) {
            logProfileFailure("delete the profile of " + webapp.title, e)
        }
    }

    private fun logProfileFailure(action: String, error: RuntimeException) {
        Log.w(TAG, "Could not " + action, error)
    }
}
