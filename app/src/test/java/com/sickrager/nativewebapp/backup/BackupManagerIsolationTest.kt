package com.sickrager.nativewebapp.backup

import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hermetic tests for the import-specific isolation transfer (refs #360/#372). */
class BackupManagerIsolationTest {

    @Test
    fun importCopyPreservesDisabledIsolation() {
        val source = WebApp("https://source.example", 1)
        source.isUseIsolatedProfile = false
        source.isAllowCookies = false
        val target = WebApp("https://target.example", 2)
        target.isUseIsolatedProfile = true

        BackupManager.copySettingsForImport(target, source)

        assertFalse(target.isUseIsolatedProfile)
        assertFalse(target.isAllowCookies)
    }

    @Test
    fun importCopyPreservesEnabledIsolation() {
        val source = WebApp("https://source.example", 1)
        source.isUseIsolatedProfile = true
        val target = WebApp("https://target.example", 2)
        target.isUseIsolatedProfile = false

        BackupManager.copySettingsForImport(target, source)

        assertTrue(target.isUseIsolatedProfile)
    }
}
