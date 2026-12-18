package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.model.Sandbox
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Hermetische Tests für die Entscheidungslogik von [Sandbox] (refs #249,
 * Bereich Sandbox-/Container-Zuweisung). Reine Testergänzung, keine
 * Produktionsänderung.
 */
@RunWith(RobolectricTestRunner::class)
class SandboxTest {

    private fun webApp(id: Int, url: String): WebApp = WebApp(url, id)

    @Test
    fun newSandboxIsUnoccupied() {
        val sandbox = Sandbox(0)
        assertTrue(sandbox.isUnoccupied())
        assertEquals(-1, sandbox.currentlyRegisteredWebapp)
    }

    @Test
    fun registerMarksSandboxAsOccupied() {
        val sandbox = Sandbox(1)
        sandbox.registerWebApp(42, "https://a.example")
        assertFalse(sandbox.isUnoccupied())
        assertEquals(42, sandbox.currentlyRegisteredWebapp)
    }

    @Test
    fun sameAppIsNotReportedAsAnotherApp() {
        val app = webApp(42, "https://a.example")
        val sandbox = Sandbox(2)
        sandbox.registerWebApp(app.ID, app.baseUrl)
        assertFalse(sandbox.isUsedByAnotherApp(app))
    }

    @Test
    fun differentIdWithSameUrlIsReportedAsAnotherApp() {
        val registered = webApp(42, "https://a.example")
        val other = webApp(43, "https://a.example")
        val sandbox = Sandbox(3)
        sandbox.registerWebApp(registered.ID, registered.baseUrl)
        assertTrue(sandbox.isUsedByAnotherApp(other))
    }

    @Test
    fun sameIdWithDifferentUrlIsReportedAsAnotherApp() {
        val registered = webApp(42, "https://a.example")
        val other = webApp(42, "https://b.example")
        val sandbox = Sandbox(4)
        sandbox.registerWebApp(registered.ID, registered.baseUrl)
        assertTrue(sandbox.isUsedByAnotherApp(other))
    }

    @Test
    fun unoccupiedSandboxNeverReportsAnotherApp() {
        val sandbox = Sandbox(5)
        assertFalse(sandbox.isUsedByAnotherApp(webApp(42, "https://a.example")))
    }

    @Test
    fun unregisterRestoresUnoccupiedState() {
        val sandbox = Sandbox(6)
        sandbox.registerWebApp(42, "https://a.example")
        sandbox.unregisterWebApp()
        assertTrue(sandbox.isUnoccupied())
        assertEquals(-1, sandbox.currentlyRegisteredWebapp)
        assertFalse(sandbox.isUsedByAnotherApp(webApp(42, "https://a.example")))
    }
}
