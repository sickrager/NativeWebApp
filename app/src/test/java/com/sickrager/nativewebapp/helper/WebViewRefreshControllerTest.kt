package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.webkit.WebView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Tests für Refresh-Gates, Einmal-Auslösung und Listener-Verdrahtung (refs #351). */
@RunWith(RobolectricTestRunner::class)
class WebViewRefreshControllerTest {

    private lateinit var layout: SwipeRefreshLayout
    private lateinit var webView: WebView
    private var enabled = true
    private var refreshCount = 0
    private lateinit var controller: WebViewRefreshController

    @Before
    fun setUp() {
        layout = mock()
        whenever(layout.context).thenReturn(RuntimeEnvironment.getApplication())
        webView = mock()
        whenever(webView.scrollY).thenReturn(0)
        whenever(webView.canScrollVertically(-1)).thenReturn(false)
        enabled = true
        refreshCount = 0
        controller = WebViewRefreshController(
            layout,
            { webView },
            { enabled },
            { refreshCount += 1 }
        )
    }

    private fun dispatchGesture(
        action: Int,
        pointers: List<MultitouchGestureHelper.Pointer>,
        actionIndex: Int = 0
    ): Boolean {
        val event = GestureMotionEvents.obtain(action, pointers, actionIndex)
        return try {
            controller.onGestureEvent(event)
        } finally {
            event.recycle()
        }
    }

    @Test
    fun refreshGateRequiresEnabledSingleTouchAtTop() {
        assertTrue(WebViewRefreshController.canRefresh(true, false, 0, false))
        assertFalse(WebViewRefreshController.canRefresh(false, false, 0, false))
        assertFalse(WebViewRefreshController.canRefresh(true, true, 0, false))
        assertFalse(WebViewRefreshController.canRefresh(true, false, 1, false))
        assertFalse(WebViewRefreshController.canRefresh(true, false, 0, true))
    }

    @Test
    fun refreshListenerIsWiredToController() {
        val captor = argumentCaptor<SwipeRefreshLayout.OnRefreshListener>()
        verify(layout).setOnRefreshListener(captor.capture())

        captor.firstValue.onRefresh()

        assertEquals(1, refreshCount)
    }

    @Test
    fun childScrollCallbackBlocksRefreshWhenGateIsClosed() {
        val captor = argumentCaptor<SwipeRefreshLayout.OnChildScrollUpCallback>()
        verify(layout).setOnChildScrollUpCallback(captor.capture())
        val callback = captor.firstValue

        assertFalse(callback.canChildScrollUp(layout, webView))

        whenever(webView.scrollY).thenReturn(10)
        assertTrue(callback.canChildScrollUp(layout, webView))
    }

    @Test
    fun disabledSettingDoesNotReloadAndStopsIndicator() {
        enabled = false

        controller.onRefreshRequested()

        assertEquals(0, refreshCount)
        verify(layout).isRefreshing = false
    }

    @Test
    fun multiTouchDoesNotReloadAndStopsIndicator() {
        controller.onMultiTouchChanged(true)

        controller.onRefreshRequested()

        assertEquals(0, refreshCount)
        verify(layout, atLeastOnce()).isRefreshing = false
    }

    @Test
    fun scrolledWebViewDoesNotReload() {
        whenever(webView.scrollY).thenReturn(20)

        controller.onRefreshRequested()

        assertEquals(0, refreshCount)
    }

    @Test
    fun missingWebViewDoesNotReload() {
        val missingController = WebViewRefreshController(
            layout,
            { null },
            { true },
            { refreshCount += 1 }
        )

        missingController.onRefreshRequested()

        assertEquals(0, refreshCount)
    }

    @Test
    fun onlyOneReloadRunsUntilRefreshIsStopped() {
        controller.onRefreshRequested()
        controller.onRefreshRequested()
        assertEquals(1, refreshCount)

        controller.stopRefreshing()
        controller.onRefreshRequested()

        assertEquals(2, refreshCount)
    }

    @Test
    fun pullIntentRequiresDownwardVerticalMovement() {
        val pointer = MultitouchGestureHelper.Pointer(4, 10f, 10f)
        assertFalse(dispatchGesture(MotionEvent.ACTION_DOWN, listOf(pointer)))
        assertFalse(
            dispatchGesture(
                MotionEvent.ACTION_MOVE,
                listOf(MultitouchGestureHelper.Pointer(4, 100f, 20f))
            )
        )

        assertTrue(
            dispatchGesture(
                MotionEvent.ACTION_MOVE,
                listOf(MultitouchGestureHelper.Pointer(4, 10f, 200f))
            )
        )
    }

    @Test
    fun pullIntentRequiresEnabledGestureStartingAtTop() {
        whenever(webView.scrollY).thenReturn(20)
        val pointer = MultitouchGestureHelper.Pointer(0, 10f, 10f)
        dispatchGesture(MotionEvent.ACTION_DOWN, listOf(pointer))
        whenever(webView.scrollY).thenReturn(0)
        assertFalse(
            dispatchGesture(
                MotionEvent.ACTION_MOVE,
                listOf(MultitouchGestureHelper.Pointer(0, 10f, 200f))
            )
        )

        enabled = false
        dispatchGesture(MotionEvent.ACTION_DOWN, listOf(pointer))
        assertFalse(
            dispatchGesture(
                MotionEvent.ACTION_MOVE,
                listOf(MultitouchGestureHelper.Pointer(0, 10f, 200f))
            )
        )
    }

    @Test
    fun additionalFingerInvalidatesPullReferenceUntilNextDown() {
        val first = MultitouchGestureHelper.Pointer(0, 10f, 10f)
        val second = MultitouchGestureHelper.Pointer(1, 100f, 10f)
        dispatchGesture(MotionEvent.ACTION_DOWN, listOf(first))
        dispatchGesture(MotionEvent.ACTION_POINTER_DOWN, listOf(first, second), actionIndex = 1)
        assertFalse(
            dispatchGesture(
                MotionEvent.ACTION_MOVE,
                listOf(MultitouchGestureHelper.Pointer(0, 10f, 200f))
            )
        )

        dispatchGesture(MotionEvent.ACTION_UP, listOf(first))
        dispatchGesture(MotionEvent.ACTION_DOWN, listOf(first))
        assertTrue(
            dispatchGesture(
                MotionEvent.ACTION_MOVE,
                listOf(MultitouchGestureHelper.Pointer(0, 10f, 200f))
            )
        )
    }

    @Test
    fun newMultiTouchStopsIndicatorButKeepsReloadGuard() {
        controller.onRefreshRequested()
        controller.onMultiTouchChanged(true)
        controller.onMultiTouchChanged(false)
        controller.onRefreshRequested()
        assertEquals(1, refreshCount)

        controller.stopRefreshing()
        controller.onRefreshRequested()

        assertEquals(2, refreshCount)
    }
}
