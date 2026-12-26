package com.sickrager.nativewebapp.helper

import android.content.Context
import android.view.MotionEvent
import android.webkit.WebView
import com.sickrager.nativewebapp.util.DiagnosticLog
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Hermetische Tests für die frühzeitige DOM-Messung aus #389. */
@RunWith(RobolectricTestRunner::class)
class ImageHitTestDiagnosticsTest {

    private lateinit var context: Context
    private lateinit var webView: WebView

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        webView = mock()
        whenever(webView.context).thenReturn(context)
        whenever(webView.resources).thenReturn(context.resources)
    }

    @After
    fun tearDown() {
        DiagnosticLog.setEnabled(context, false)
    }

    @Test
    fun actionDownCapturesDomWhenDiagnosticsAreEnabled() {
        DiagnosticLog.setEnabled(context, true)
        val event = motionEvent(MotionEvent.ACTION_DOWN)
        try {
            ImageHitTestDiagnostics.recordTouch(webView, event)
        } finally {
            event.recycle()
        }

        val script = argumentCaptor<String>()
        verify(webView).evaluateJavascript(script.capture(), any())
        assertTrue(script.firstValue.contains("const plainX = 10.000 / density;"))
        assertTrue(script.firstValue.contains("const plainY = 20.000 / density;"))
        assertTrue(script.firstValue.contains("document.elementsFromPoint(visualX, visualY)"))
    }

    @Test
    fun actionDownDoesNotCaptureDomWhenDiagnosticsAreDisabled() {
        DiagnosticLog.setEnabled(context, false)
        val event = motionEvent(MotionEvent.ACTION_DOWN)
        try {
            ImageHitTestDiagnostics.recordTouch(webView, event)
        } finally {
            event.recycle()
        }

        verify(webView, never()).evaluateJavascript(any(), any())
    }

    @Test
    fun actionMoveDoesNotCaptureDom() {
        DiagnosticLog.setEnabled(context, true)
        val event = motionEvent(MotionEvent.ACTION_MOVE)
        try {
            ImageHitTestDiagnostics.recordTouch(webView, event)
        } finally {
            event.recycle()
        }

        verify(webView, never()).evaluateJavascript(any(), any())
    }

    private fun motionEvent(action: Int): MotionEvent =
        MotionEvent.obtain(100L, 100L, action, 10f, 20f, 0)
}
