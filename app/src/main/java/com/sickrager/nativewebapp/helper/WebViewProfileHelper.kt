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
 * The profile must be assigned BEFORE the WebView loads its first page (the
 * AndroidX Profile API does not allow reassigning a profile afterwards).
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
     * the UI thread before the first load. Returns the assigned profile or
     * null if the device WebView does not support MULTI_PROFILE.
     */
    @JvmStatic
    fun assignProfile(webView: WebView, webapp: WebApp): Profile? {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            Log.w(TAG, "MULTI_PROFILE not supported by the WebView provider; " + webapp.title + " runs on the default profile")
            return null
        }
        if (!webapp.isUseIsolatedProfile) {
            Log.i(TAG, webapp.title + " runs on the default profile (sandbox disabled, refs #360)")
            return null
        }
        // WebViewCompat.setProfile takes the profile NAME (webkit 1.14.0); the
        // profile object itself is created by ProfileStore.getOrCreateProfile.
        val profileName = profileNameFor(webapp)
        ProfileStore.getInstance().getOrCreateProfile(profileName)
        WebViewCompat.setProfile(webView, profileName)
        return ProfileStore.getInstance().getProfile(profileName)
    }

    /**
     * Cookie manager of the web app's profile, or the global manager when
     * profiles are unavailable. Cookie acceptance must be configured on the
     * profile-local manager, otherwise the settings would leak between web
     * apps.
     */
    @JvmStatic
    fun cookieManagerFor(webapp: WebApp): CookieManager {
        if (!webapp.isUseIsolatedProfile) return CookieManager.getInstance()
        return if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            try {
                ProfileStore.getInstance().getProfile(profileNameFor(webapp))?.cookieManager
                    ?: CookieManager.getInstance()
            } catch (e: RuntimeException) {
                Log.w(TAG, "Could not obtain the profile cookie manager for " + webapp.title, e)
                CookieManager.getInstance()
            }
        } else {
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
            if (ProfileStore.getInstance().getProfile(name) != null) {
                ProfileStore.getInstance().deleteProfile(name)
            }
        } catch (e: RuntimeException) {
            Log.w(TAG, "Could not delete the profile of " + webapp.title, e)
        }
    }
}