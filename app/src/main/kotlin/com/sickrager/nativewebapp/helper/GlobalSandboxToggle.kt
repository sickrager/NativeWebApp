package com.sickrager.nativewebapp.helper

import com.sickrager.nativewebapp.model.WebApp

/**
 * Pure logic of the global sandbox switch in the main overview (refs #360/#372).
 *
 * Enabled means that every active web app uses its own WebView profile. Disabled
 * means that web apps share the default profile. The switch is ON only when every
 * active web app is isolated; an empty active list counts as isolated because new
 * web apps default to isolation.
 */
object GlobalSandboxToggle {

    fun allActiveWebAppsIsolated(apps: List<WebApp>): Boolean =
        apps.filter { it.isActiveEntry }.all { it.isUseIsolatedProfile }

    /** Applies the requested state to every existing entry, including inactive ones. */
    fun applyIsolationToAll(apps: List<WebApp>, enabled: Boolean) {
        for (app in apps) {
            app.isUseIsolatedProfile = enabled
        }
    }
}
