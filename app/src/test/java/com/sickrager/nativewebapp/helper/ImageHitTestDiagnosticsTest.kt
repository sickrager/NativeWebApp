package com.sickrager.nativewebapp.helper

import android.content.Context
import android.os.Looper
import android.view.MotionEvent
import android.webkit.ValueCallback
import android.webkit.WebSettings
import android.webkit.WebView
import com.sickrager.nativewebapp.util.DiagnosticLog
import java.time.Duration
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** Hermetische Tests für DOM-Messung und Bild-Fallback aus #389. */
@RunWith(RobolectricTestRunner::class)
class ImageHitTestDiagnosticsTest {

    private lateinit var context: Context
    private lateinit var webView: WebView
    private lateinit var settings: WebSettings

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        webView = mock()
        settings = mock()
        whenever(webView.context).thenReturn(context)
        whenever(webView.resources).thenReturn(context.resources)
        whenever(webView.settings).thenReturn(settings)
        DiagnosticLog.setEnabled(context, false)
    }

    @After
    fun tearDown() {
        DiagnosticLog.setEnabled(context, false)
        DiagnosticLog.logFile(context).delete()
    }

    @Test
    fun actionDownCapturesDomWhenDiagnosticsAreEnabled() {
        DiagnosticLog.setEnabled(context, true)
        record(MotionEvent.ACTION_DOWN)

        val script = argumentCaptor<String>()
        verify(webView).evaluateJavascript(script.capture(), any())
        assertTrue(script.firstValue.contains("const plainX = 10.000 / density;"))
        assertTrue(script.firstValue.contains("const plainY = 20.000 / density;"))
        assertTrue(script.firstValue.contains("document.elementsFromPoint(visualX, visualY)"))
    }

    @Test
    fun actionDownDoesNotCaptureDomWhenDiagnosticsAreDisabled() {
        DiagnosticLog.setEnabled(context, false)
        record(MotionEvent.ACTION_DOWN)

        verify(webView, never()).evaluateJavascript(any(), any())

        DiagnosticLog.setEnabled(context, true)
        DiagnosticLog.logFile(context).delete()
        prepareMenu()
        ImageHitTestDiagnostics.imageUrl(webView)
        assertTrue(logText().contains("dom=unavailable reason=diagnosticsDisabledAtDown"))
    }

    @Test
    fun actionMoveDoesNotCaptureDom() {
        DiagnosticLog.setEnabled(context, true)
        record(MotionEvent.ACTION_MOVE)

        verify(webView, never()).evaluateJavascript(any(), any())
    }

    @Test
    fun downDomIsStoredUntilMenuOpens() {
        DiagnosticLog.setEnabled(context, true)
        DiagnosticLog.logFile(context).delete()
        record(MotionEvent.ACTION_DOWN)
        val callback = argumentCaptor<ValueCallback<String>>()
        verify(webView).evaluateJavascript(any(), callback.capture())

        callback.firstValue.onReceiveValue("\"down-dom\"")
        assertFalse(logText().contains("domDown"))

        prepareMenu()
        ImageHitTestDiagnostics.imageUrl(webView)

        assertTrue(logText().contains("domDown down=100 dom=\"down-dom\""))
    }

    @Test
    fun lateDownDomIsLoggedAfterMenuOpens() {
        DiagnosticLog.setEnabled(context, true)
        DiagnosticLog.logFile(context).delete()
        record(MotionEvent.ACTION_DOWN)
        prepareMenu()
        ImageHitTestDiagnostics.imageUrl(webView)
        val callbacks = argumentCaptor<ValueCallback<String>>()
        verify(webView, times(2)).evaluateJavascript(any(), callbacks.capture())
        assertTrue(logText().contains("domDown down=100 dom=pending"))

        callbacks.allValues[0].onReceiveValue("\"late-down-dom\"")

        assertTrue(logText().contains("domDown down=100 dom=\"late-down-dom\""))
    }

    @Test
    fun unknownTypeUsesDomFallback() {
        prepareHitType(0, null)
        whenever(settings.javaScriptEnabled).thenReturn(true)
        record(MotionEvent.ACTION_DOWN)
        var calls = 0
        var resolved: String? = null

        ImageHitTestDiagnostics.resolveImageUrl(webView) {
            calls++
            resolved = it
        }

        val callback = argumentCaptor<ValueCallback<String>>()
        verify(webView).evaluateJavascript(any(), callback.capture())
        assertEquals(0, calls)
        callback.firstValue.onReceiveValue(domResult("https://example.test/image.png"))
        assertEquals(1, calls)
        assertEquals("https://example.test/image.png", resolved)
    }

    @Test
    fun nonImageTypeDoesNotUseDomFallback() {
        prepareHitType(7, "https://example.test/")
        var calls = 0
        var resolved: String? = null

        ImageHitTestDiagnostics.resolveImageUrl(webView) {
            calls++
            resolved = it
        }

        assertEquals(1, calls)
        assertNull(resolved)
        verify(webView, never()).evaluateJavascript(any(), any())
    }

    @Test
    fun nativeImageTypeReturnsImmediately() {
        prepareHitType(5, "https://example.test/native.png")
        var calls = 0
        var resolved: String? = null

        ImageHitTestDiagnostics.resolveImageUrl(webView) {
            calls++
            resolved = it
        }

        assertEquals(1, calls)
        assertEquals("https://example.test/native.png", resolved)
        verify(webView, never()).evaluateJavascript(any(), any())
    }

    @Test
    fun unknownTypeWithoutJavascriptReturnsNull() {
        prepareHitType(0, null)
        whenever(settings.javaScriptEnabled).thenReturn(false)
        record(MotionEvent.ACTION_DOWN)
        var calls = 0
        var resolved: String? = null

        ImageHitTestDiagnostics.resolveImageUrl(webView) {
            calls++
            resolved = it
        }

        assertEquals(1, calls)
        assertNull(resolved)
        verify(webView, never()).evaluateJavascript(any(), any())
    }

    @Test
    fun unknownTypeWithoutTouchDownReturnsNull() {
        prepareHitType(0, null)
        whenever(settings.javaScriptEnabled).thenReturn(true)
        var calls = 0
        var resolved: String? = null

        ImageHitTestDiagnostics.resolveImageUrl(webView) {
            calls++
            resolved = it
        }

        assertEquals(1, calls)
        assertNull(resolved)
        verify(webView, never()).evaluateJavascript(any(), any())
    }

    @Test
    fun unknownTypeTimesOutOnlyOnce() {
        prepareHitType(0, null)
        whenever(settings.javaScriptEnabled).thenReturn(true)
        record(MotionEvent.ACTION_DOWN)
        var calls = 0
        var resolved: String? = null

        ImageHitTestDiagnostics.resolveImageUrl(webView) {
            calls++
            resolved = it
        }

        val callback = argumentCaptor<ValueCallback<String>>()
        verify(webView).evaluateJavascript(any(), callback.capture())
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1001))
        assertEquals(1, calls)
        assertNull(resolved)

        callback.firstValue.onReceiveValue(domResult("https://example.test/late.png"))
        assertEquals(1, calls)
        assertNull(resolved)
    }

    private fun record(action: Int) {
        val event = MotionEvent.obtain(100L, 100L, action, 10f, 20f, 0)
        try {
            ImageHitTestDiagnostics.recordTouch(webView, event)
        } finally {
            event.recycle()
        }
    }

    private fun prepareMenu() {
        prepareHitType(0, null)
    }

    private fun prepareHitType(type: Int, extra: String?) {
        val hitResult = mock<WebView.HitTestResult>()
        whenever(hitResult.type).thenReturn(type)
        whenever(hitResult.extra).thenReturn(extra)
        whenever(webView.hitTestResult).thenReturn(hitResult)
    }

    private fun domResult(url: String?): String {
        val json = JSONObject().put("fallbackImageUrl", url ?: JSONObject.NULL).toString()
        return JSONObject.quote(json)
    }

    private fun logText(): String {
        val file = DiagnosticLog.logFile(context)
        return if (file.exists()) file.readText() else ""
    }
}
