package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Robolectric-Integrationstests für den stabilen WebView-Dispatcher (refs #343). */
@RunWith(RobolectricTestRunner::class)
class DiagnosticWebViewTest {

    private lateinit var webView: DiagnosticWebView
    private val calls = mutableListOf<String>()
    private var persistentResult = false

    @Before
    fun setUp() {
        webView = DiagnosticWebView(RuntimeEnvironment.getApplication())
        webView.removeAllViews()
        webView.layout(0, 0, 100, 100)
        calls.clear()
        persistentResult = false
    }

    private fun persistentListener() = View.OnTouchListener { _, _ ->
        calls += "persistent"
        persistentResult
    }

    private fun externalListener(name: String) = View.OnTouchListener { _, _ ->
        calls += name
        true
    }

    private fun dispatchDown(): Boolean {
        val event = MotionEvent.obtain(100L, 100L, MotionEvent.ACTION_DOWN, 10f, 10f, 0)
        return try {
            webView.dispatchTouchEvent(event)
        } finally {
            event.recycle()
        }
    }

    @Test
    fun persistentListenerSurvivesExternalReplacementAndRemoval() {
        persistentResult = true
        webView.setGestureTouchListener(persistentListener())
        webView.setOnTouchListener(externalListener("external"))
        assertTrue(dispatchDown())
        webView.setOnTouchListener(null)
        assertTrue(dispatchDown())
        assertEquals(listOf("persistent", "persistent"), calls)
    }

    @Test
    fun externalListenerIsDelegatedAndReplaceable() {
        webView.setGestureTouchListener(persistentListener())
        webView.setOnTouchListener(externalListener("first"))
        assertTrue(dispatchDown())
        webView.setOnTouchListener(externalListener("second"))
        assertTrue(dispatchDown())
        assertEquals(listOf("persistent", "first", "persistent", "second"), calls)
    }

    @Test
    fun persistentConsumptionSkipsExternalListener() {
        persistentResult = true
        webView.setGestureTouchListener(persistentListener())
        webView.setOnTouchListener(externalListener("external"))
        assertTrue(dispatchDown())
        assertEquals(listOf("persistent"), calls)
    }

    @Test
    fun externalRemovalDuringCallbackKeepsPersistentListener() {
        webView.setGestureTouchListener(persistentListener())
        webView.setOnTouchListener(
            View.OnTouchListener { _, _ ->
                calls += "external"
                webView.setOnTouchListener(null)
                true
            }
        )
        assertTrue(dispatchDown())
        persistentResult = true
        assertTrue(dispatchDown())
        assertEquals(listOf("persistent", "external", "persistent"), calls)
    }
}
