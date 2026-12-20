package com.sickrager.nativewebapp.helper

import com.sickrager.nativewebapp.model.WebApp

/**
 * Pure logic of the global sandbox switch in the main overview (refs #360).
 *
 * "Sandbox" on the profile track means per-app WebView profiles: enabled,
 * every web app runs isolated; disabled, all web apps share the app's
 * default profile. The switch is ON when every web app handed in is isolated
 * (an empty list counts as isolated because new web apps default to it).
 */
object GlobalSandboxToggle {

    fun allWebAppsIsolated(apps: List<WebApp>): Boolean =
        apps.all { it.isUseIsolatedProfile }

    fun applyIsolationToAll(apps: List<WebApp>, enabled: Boolean) {
        for (app in apps) {
            app.isUseIsolatedProfile = enabled
        }
    }
}
