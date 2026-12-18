package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.model.SandboxManager
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Hermetische Tests für die Container-Vergabe und die Registrierung von
 * [SandboxManager] (refs #249, Bereich Sandbox-/Container-Zuweisung).
 * Reine Testergänzung, keine Produktionsänderung.
 *
 * Der Manager ist ein JVM-Singleton; [resetManager] leert die Sandboxes und
 * setzt den Vergabezähler zurück, damit die Tests reihenfolgeunabhängig
 * bleiben. Der Unregister-Pfad liest über DataManager.getWebApp den
 * App-Kontext; dieser ist unter Robolectric wie in den bestehenden
 * DataManager-Tests verfügbar.
 */
@RunWith(RobolectricTestRunner::class)
class SandboxManagerTest {

    private lateinit var manager: SandboxManager

    @Before
    fun resetManager() {
        manager = SandboxManager.getInstance()!!
        for (index in 0..7) {
            manager.unregisterWebAppFromSandbox(index)
        }
        manager.nextContainer = 0
    }

    private fun webApp(id: Int, url: String, containerId: Int): WebApp =
        WebApp(url, id).apply { this.containerId = containerId }

    @Test
    fun containerIdsAreSequentialAndWrapAfterEight() {
        val assigned = (1..10).map { manager.calculateNextFreeContainerId() }
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 6, 7, 0, 1), assigned)
    }

    @Test
    fun invalidContainerIdsAreNotRegistered() {
        val negative = webApp(1, "https://a.example", -1)
        val tooLarge = webApp(2, "https://b.example", 8)
        manager.registerWebAppToSandbox(negative)
        manager.registerWebAppToSandbox(tooLarge)
        assertFalse(manager.isSandboxUsedByAnotherApp(negative))
        assertFalse(manager.isSandboxUsedByAnotherApp(tooLarge))
    }

    @Test
    fun collisionCheckReturnsFalseForInvalidContainerIds() {
        assertFalse(manager.isSandboxUsedByAnotherApp(webApp(1, "https://a.example", -1)))
        assertFalse(manager.isSandboxUsedByAnotherApp(webApp(2, "https://b.example", 8)))
    }

    @Test
    fun registeredAppDoesNotCollideWithItselfButWithOtherApps() {
        val first = webApp(1, "https://a.example", 2)
        val second = webApp(2, "https://b.example", 2)
        val elsewhere = webApp(3, "https://c.example", 3)
        manager.registerWebAppToSandbox(first)
        assertFalse(manager.isSandboxUsedByAnotherApp(first))
        assertTrue(manager.isSandboxUsedByAnotherApp(second))
        assertFalse(manager.isSandboxUsedByAnotherApp(elsewhere))
    }

    @Test
    fun unregisterFreesTheSandboxForOtherApps() {
        val first = webApp(1, "https://a.example", 2)
        val second = webApp(2, "https://b.example", 2)
        manager.registerWebAppToSandbox(first)
        manager.unregisterWebAppFromSandbox(2)
        assertFalse(manager.isSandboxUsedByAnotherApp(second))
    }

    @Test
    fun unregisterWithInvalidIdAndOnEmptySandboxIsNoOp() {
        manager.unregisterWebAppFromSandbox(-1)
        manager.unregisterWebAppFromSandbox(8)
        manager.unregisterWebAppFromSandbox(4)
        assertFalse(manager.isSandboxUsedByAnotherApp(webApp(1, "https://a.example", 4)))
    }
}
