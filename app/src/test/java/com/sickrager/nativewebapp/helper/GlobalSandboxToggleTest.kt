package com.sickrager.nativewebapp.helper

import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Hermetic tests for the global sandbox switch logic (refs #360): the switch
 * state is ON when every web app is isolated, and applying the switch flips
 * the isolation flag of every web app, including inactive entries.
 */
class GlobalSandboxToggleTest {

    private fun app(isolated: Boolean): WebApp {
        val webApp = WebApp("https://example.org", 0)
        webApp.isUseIsolatedProfile = isolated
        return webApp
    }

    @Test
    fun allIsolatedWhenEveryAppIsolated() {
        assertTrue(GlobalSandboxToggle.allWebAppsIsolated(listOf(app(true), app(true))))
    }

    @Test
    fun notIsolatedWhenOneAppSharesProfile() {
        assertFalse(GlobalSandboxToggle.allWebAppsIsolated(listOf(app(true), app(false))))
    }

    @Test
    fun emptyListCountsAsIsolated() {
        assertTrue(GlobalSandboxToggle.allWebAppsIsolated(emptyList()))
    }

    @Test
    fun applyIsolationToAllEnablesEveryApp() {
        val apps = listOf(app(false), app(false))
        GlobalSandboxToggle.applyIsolationToAll(apps, true)
        assertTrue(apps.all { it.isUseIsolatedProfile })
    }

    @Test
    fun applyIsolationToAllDisablesEveryApp() {
        val apps = listOf(app(true), app(true))
        GlobalSandboxToggle.applyIsolationToAll(apps, false)
        assertTrue(apps.none { it.isUseIsolatedProfile })
    }
}
