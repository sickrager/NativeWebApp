package com.sickrager.nativewebapp.helper

import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hermetic tests for active-only state and all-entry application (refs #360/#372). */
class GlobalSandboxToggleTest {

    private fun app(isolated: Boolean, active: Boolean = true): WebApp {
        val webApp = WebApp("https://example.org", 0)
        webApp.isUseIsolatedProfile = isolated
        webApp.isActiveEntry = active
        return webApp
    }

    @Test
    fun allActiveAppsIsolatedReturnsTrue() {
        assertTrue(GlobalSandboxToggle.allActiveWebAppsIsolated(listOf(app(true), app(true))))
    }

    @Test
    fun oneActiveAppWithSharedProfileReturnsFalse() {
        assertFalse(GlobalSandboxToggle.allActiveWebAppsIsolated(listOf(app(true), app(false))))
    }

    @Test
    fun inactiveAppWithSharedProfileIsIgnored() {
        val apps = listOf(app(true), app(false, active = false))
        assertTrue(GlobalSandboxToggle.allActiveWebAppsIsolated(apps))
    }

    @Test
    fun emptyActiveListCountsAsIsolated() {
        assertTrue(GlobalSandboxToggle.allActiveWebAppsIsolated(emptyList()))
        assertTrue(GlobalSandboxToggle.allActiveWebAppsIsolated(listOf(app(false, active = false))))
    }

    @Test
    fun applyIsolationToAllEnablesActiveAndInactiveEntries() {
        val apps = listOf(app(false), app(false, active = false))
        GlobalSandboxToggle.applyIsolationToAll(apps, true)
        assertTrue(apps.all { it.isUseIsolatedProfile })
    }

    @Test
    fun applyIsolationToAllDisablesActiveAndInactiveEntries() {
        val apps = listOf(app(true), app(true, active = false))
        GlobalSandboxToggle.applyIsolationToAll(apps, false)
        assertTrue(apps.none { it.isUseIsolatedProfile })
    }
}
