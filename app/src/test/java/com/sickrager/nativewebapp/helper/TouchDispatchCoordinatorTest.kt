package com.sickrager.nativewebapp.helper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hermetische Tests für persistente und austauschbare Touch-Handler (refs #343). */
class TouchDispatchCoordinatorTest {

    @Test
    fun noHandlersReturnsFalse() {
        val coordinator = TouchDispatchCoordinator<String>()
        assertFalse(coordinator.dispatch("down"))
    }

    @Test
    fun externalHandlerCanBeReplacedWithoutTouchingPersistentHandler() {
        val coordinator = TouchDispatchCoordinator<String>()
        val calls = mutableListOf<String>()
        coordinator.setPersistentHandler { event ->
            calls += "persistent:$event"
            false
        }
        coordinator.setExternalHandler { event ->
            calls += "first:$event"
            true
        }
        assertTrue(coordinator.dispatch("one"))
        coordinator.setExternalHandler { event ->
            calls += "second:$event"
            true
        }
        assertTrue(coordinator.dispatch("two"))
        assertEquals(
            listOf("persistent:one", "first:one", "persistent:two", "second:two"),
            calls
        )
    }

    @Test
    fun externalRemovalKeepsPersistentHandler() {
        val coordinator = TouchDispatchCoordinator<String>()
        val calls = mutableListOf<String>()
        coordinator.setPersistentHandler { event ->
            calls += event
            true
        }
        coordinator.setExternalHandler { error("must not be called") }
        coordinator.setExternalHandler(null)
        assertTrue(coordinator.dispatch("down"))
        assertEquals(listOf("down"), calls)
    }

    @Test
    fun persistentConsumptionSkipsExternalHandler() {
        val coordinator = TouchDispatchCoordinator<String>()
        val calls = mutableListOf<String>()
        coordinator.setPersistentHandler { event ->
            calls += "persistent:$event"
            true
        }
        coordinator.setExternalHandler { event ->
            calls += "external:$event"
            false
        }
        assertTrue(coordinator.dispatch("move"))
        assertEquals(listOf("persistent:move"), calls)
    }

    @Test
    fun externalResultIsPreservedWhenPersistentDoesNotConsume() {
        val coordinator = TouchDispatchCoordinator<String>()
        coordinator.setPersistentHandler { false }
        coordinator.setExternalHandler { true }
        assertTrue(coordinator.dispatch("down"))
        coordinator.setExternalHandler { false }
        assertFalse(coordinator.dispatch("up"))
    }

    @Test
    fun externalHandlerCanRemoveItselfDuringCallback() {
        val coordinator = TouchDispatchCoordinator<String>()
        val calls = mutableListOf<String>()
        coordinator.setPersistentHandler { event ->
            calls += "persistent:$event"
            false
        }
        coordinator.setExternalHandler { event ->
            calls += "external:$event"
            coordinator.setExternalHandler(null)
            true
        }
        assertTrue(coordinator.dispatch("up"))
        assertEquals(listOf("persistent:up", "external:up"), calls)
        assertFalse(coordinator.dispatch("cancel"))
        assertEquals(
            listOf("persistent:up", "external:up", "persistent:cancel"),
            calls
        )
    }

    @Test
    fun persistentHandlerCanBeClearedExplicitly() {
        val coordinator = TouchDispatchCoordinator<String>()
        val calls = mutableListOf<String>()
        coordinator.setPersistentHandler { event ->
            calls += "persistent:$event"
            true
        }
        coordinator.setPersistentHandler(null)
        coordinator.setExternalHandler { event ->
            calls += "external:$event"
            true
        }
        assertTrue(coordinator.dispatch("down"))
        assertEquals(listOf("external:down"), calls)
    }
}
