package com.sickrager.nativewebapp.helper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hermetische JVM-Tests für Gruppierung, Begrenzung und Leerung des Move-Puffers (refs #339). */
class GestureTraceBufferTest {

    private fun move(key: GestureTraceBuffer.GroupKey, sequence: Long, eventTime: Long = sequence) =
        GestureTraceBuffer.Move(key, sequence, eventTime, "id=$sequence", "")

    @Test
    fun groupsMovesByGestureStationAndOwner() {
        val buffer = GestureTraceBuffer()
        val activity = GestureTraceBuffer.GroupKey("g1", "Activity", "ownerA")
        val webView = GestureTraceBuffer.GroupKey("g1", "WebView", "ownerA")
        val otherOwner = GestureTraceBuffer.GroupKey("g1", "Activity", "ownerB")
        buffer.add(move(activity, 1L, 10L))
        buffer.add(move(activity, 2L, 20L))
        buffer.add(move(webView, 3L, 30L))
        buffer.add(move(otherOwner, 4L, 40L))

        val result = buffer.drain()

        assertEquals(3, result.summaries.size)
        val summary = result.summaries.first()
        assertEquals(activity, summary.key)
        assertEquals(2, summary.count)
        assertEquals(1L, summary.first.sequence)
        assertEquals(2L, summary.last.sequence)
        assertEquals(10L, summary.first.eventTime)
        assertEquals(20L, summary.last.eventTime)
        assertEquals(0L, result.dropped)
        assertEquals(0, buffer.size())
    }

    @Test
    fun capacityDropsMovesAndDrainResetsCounter() {
        val buffer = GestureTraceBuffer(capacity = 1)
        val key = GestureTraceBuffer.GroupKey("g1", "Activity", "owner")
        buffer.add(move(key, 1L))
        buffer.add(move(key, 2L))
        buffer.add(move(key, 3L))

        val firstDrain = buffer.drain()
        assertEquals(1, firstDrain.summaries.size)
        assertEquals(1, firstDrain.summaries.first().count)
        assertEquals(2L, firstDrain.dropped)

        val secondDrain = buffer.drain()
        assertTrue(secondDrain.summaries.isEmpty())
        assertEquals(0L, secondDrain.dropped)
    }

    @Test
    fun emptyDrainReturnsEmptyResult() {
        val result = GestureTraceBuffer().drain()
        assertTrue(result.summaries.isEmpty())
        assertEquals(0L, result.dropped)
    }

    @Test
    fun summaryKeepsPointersAndDetails() {
        val buffer = GestureTraceBuffer()
        val key = GestureTraceBuffer.GroupKey("g7", "Listener", "webview")
        buffer.add(GestureTraceBuffer.Move(key, 5L, 50L, "7=1.0,2.0;9=3.0,4.0", "handled=false"))
        buffer.add(GestureTraceBuffer.Move(key, 6L, 60L, "7=5.0,6.0;9=7.0,8.0", "handled=true"))

        val summary = buffer.drain().summaries.single()

        assertEquals("7=1.0,2.0;9=3.0,4.0", summary.first.pointers)
        assertEquals("7=5.0,6.0;9=7.0,8.0", summary.last.pointers)
        assertEquals("handled=true", summary.last.details)
    }
}
