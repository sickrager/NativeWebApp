package com.sickrager.nativewebapp

import com.sickrager.nativewebapp.util.App
import com.sickrager.nativewebapp.util.DiagnosticLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Hermetic tests for the optional diagnostic log (refs #196): disabled by
 * default (writes nothing), timestamped entries while enabled, and a bounded
 * file size.
 */
@RunWith(RobolectricTestRunner::class)
class DiagnosticLogTest {

    @Test
    fun disabledLogWritesNothing() {
        val context = App.getAppContext()!!
        DiagnosticLog.setEnabled(context, false)
        DiagnosticLog.logFile(context).delete()
        DiagnosticLog.i("Test", "should not be logged")
        val file = DiagnosticLog.logFile(context)
        assertFalse(file.exists() && file.readText().contains("should not be logged"))
    }

    @Test
    fun enabledLogWritesTaggedEntries() {
        val context = App.getAppContext()!!
        DiagnosticLog.setEnabled(context, true)
        DiagnosticLog.i("Test", "hello diagnostic")
        val text = DiagnosticLog.logFile(context).readText()
        assertTrue(text.contains(" I/Test: hello diagnostic"))
        DiagnosticLog.setEnabled(context, false)
    }

    @Test
    fun logIsBoundedToMaxSize() {
        val context = App.getAppContext()!!
        DiagnosticLog.setEnabled(context, true)
        repeat(600) { DiagnosticLog.i("Test", "x".repeat(200)) }
        assertTrue(DiagnosticLog.logFile(context).length() <= DiagnosticLog.MAX_LOG_BYTES)
        DiagnosticLog.setEnabled(context, false)
    }

    @Test
    fun concurrentLogWritesKeepCompleteLines() {
        val context = App.getAppContext()!!
        DiagnosticLog.setEnabled(context, true)
        val file = DiagnosticLog.logFile(context)
        file.delete()
        val threads = (1..4).map { threadId ->
            Thread {
                repeat(25) { messageId ->
                    DiagnosticLog.i("Test", "thread=$threadId message=$messageId")
                }
            }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        val lines = file.readLines()
        assertEquals(100, lines.size)
        assertTrue(lines.all { line ->
            line.contains(" I/Test: thread=") && line.contains(" message=")
        })
        DiagnosticLog.setEnabled(context, false)
    }
}
