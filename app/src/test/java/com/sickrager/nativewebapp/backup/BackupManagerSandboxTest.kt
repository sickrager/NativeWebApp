package com.sickrager.nativewebapp.backup

import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Hermetic tests for the sandbox state restoration during the full backup
 * import (refs #357): the import must carry isUseContainer over to the
 * imported copy and always assign the fresh container id handed in by the
 * caller; a source without sandbox must never receive a container id.
 */
class BackupManagerSandboxTest {

    private fun source(url: String, useContainer: Boolean, containerId: Int): WebApp {
        val app = WebApp(url, 0)
        app.isUseContainer = useContainer
        app.containerId = containerId
        return app
    }

    @Test
    fun sandboxedSourceKeepsSandboxAndGetsFreshContainer() {
        val newApp = WebApp("https://example.org", 1)
        BackupManager.applySandboxState(newApp, source("https://example.org", true, 0), 5)
        assertEquals(true, newApp.isUseContainer)
        assertEquals(5, newApp.containerId)
    }

    @Test
    fun nonSandboxedSourceLosesContainer() {
        val newApp = WebApp("https://example.org", 1)
        BackupManager.applySandboxState(newApp, source("https://example.org", false, 3), 5)
        assertEquals(false, newApp.isUseContainer)
        assertEquals(Const.NO_CONTAINER, newApp.containerId)
    }

    @Test
    fun sandboxedSourceWithoutValidContainerStillSandboxed() {
        val newApp = WebApp("https://example.org", 1)
        BackupManager.applySandboxState(newApp, source("https://example.org", true, Const.NO_CONTAINER), 2)
        assertEquals(true, newApp.isUseContainer)
        assertEquals(2, newApp.containerId)
    }
}
