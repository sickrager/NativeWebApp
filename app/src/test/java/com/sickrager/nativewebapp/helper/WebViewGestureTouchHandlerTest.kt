package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.model.WebApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Integrationstests für beobachtende Gesten ohne Touch-Konsumierung (refs #351). */
@RunWith(RobolectricTestRunner::class)
class WebViewGestureTouchHandlerTest {

    private lateinit var view: View
    private lateinit var settings: GlobalSettings
    private lateinit var actions: MutableList<MultitouchGestureHelper.Action>
    private var settingsReads = 0
    private var desktop = false
    private lateinit var handler: WebViewGestureTouchHandler

    @Before
    fun setUp() {
        view = View(RuntimeEnvironment.getApplication())
        settings = mock()
        whenever(settings.isTwoFingerMultitouch).thenReturn(true)
        actions = mutableListOf()
        settingsReads = 0
        desktop = false
        handler = WebViewGestureTouchHandler(
            desktopProvider = { desktop },
            settingsProvider = {
                settingsReads += 1
                settings
            },
            threshold = 50f,
            actionExecutor = { action -> actions += action }
        )
    }

    private fun pointer(id: Int, x: Float, y: Float = 100f) =
        MultitouchGestureHelper.Pointer(id, x, y)

    private fun send(
        action: Int,
        pointers: List<MultitouchGestureHelper.Pointer>,
        actionIndex: Int = 0
    ) {
        val event = GestureMotionEvents.obtain(action, pointers, actionIndex)
        try {
            handler.onTouchEvent(view, event)
        } finally {
            event.recycle()
        }
    }

    private fun swipe(start: List<MultitouchGestureHelper.Pointer>, end: List<MultitouchGestureHelper.Pointer>) {
        send(MotionEvent.ACTION_DOWN, listOf(start.first()))
        send(MotionEvent.ACTION_POINTER_DOWN, start, actionIndex = 1)
        send(MotionEvent.ACTION_MOVE, end)
        send(MotionEvent.ACTION_POINTER_UP, end, actionIndex = 0)
    }

    private fun finishWithRemainingPointer(end: List<MultitouchGestureHelper.Pointer>) {
        send(MotionEvent.ACTION_UP, listOf(end[1]))
    }

    @Test
    fun horizontalNavigationExecutesOnlyOnceAtFinalUp() {
        val start = listOf(pointer(0, 500f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f), pointer(1, 100f, 300f))

        swipe(start, end)
        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
        assertEquals(0, settingsReads)

        finishWithRemainingPointer(end)
        finishWithRemainingPointer(end)

        assertEquals(listOf(MultitouchGestureHelper.Action.GO_FORWARD), actions)
        assertEquals(2, settingsReads)
    }

    @Test
    fun swappedPointerIndicesKeepStableIdentities() {
        val start = listOf(pointer(7, 500f), pointer(3, 500f, 300f))
        val end = listOf(pointer(3, 100f, 300f), pointer(7, 100f))

        swipe(start, end)
        finishWithRemainingPointer(end)

        assertEquals(listOf(MultitouchGestureHelper.Action.GO_FORWARD), actions)
    }

    @Test
    fun pinchDoesNotExecuteNavigation() {
        val start = listOf(pointer(0, 100f), pointer(1, 300f))
        val end = listOf(pointer(0, 200f), pointer(1, 600f))

        swipe(start, end)
        finishWithRemainingPointer(end)

        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
    }

    @Test
    fun cancelClearsPendingAction() {
        val start = listOf(pointer(0, 500f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f), pointer(1, 100f, 300f))

        swipe(start, end)
        send(MotionEvent.ACTION_CANCEL, end)
        finishWithRemainingPointer(end)

        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
    }

    @Test
    fun disabledSettingSuppressesNavigation() {
        whenever(settings.isTwoFingerMultitouch).thenReturn(false)
        val start = listOf(pointer(0, 500f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f), pointer(1, 100f, 300f))

        swipe(start, end)
        finishWithRemainingPointer(end)

        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
    }

    @Test
    fun desktopModeResetsWithoutReadingSettings() {
        desktop = true
        val start = listOf(pointer(0, 500f), pointer(1, 500f, 300f))
        val end = listOf(pointer(0, 100f), pointer(1, 100f, 300f))

        swipe(start, end)
        finishWithRemainingPointer(end)

        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
        assertEquals(0, settingsReads)
    }

    @Test
    fun loggedVerticalGestureDoesNotExecuteBackOrReload() {
        val start = listOf(
            pointer(0, 213.0625f, 1687.6875f),
            pointer(1, 1163.875f, 750.25f)
        )
        val end = listOf(
            pointer(0, 536.3125f, 1783.375f),
            pointer(1, 740.125f, 1257.25f)
        )

        swipe(start, end)
        finishWithRemainingPointer(end)

        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
    }

    @Test
    fun threeFingerSwipeDoesNotExecuteNavigation() {
        val start = listOf(
            pointer(0, 500f),
            pointer(1, 500f, 300f),
            pointer(2, 500f, 500f)
        )
        val end = listOf(
            pointer(0, 100f),
            pointer(1, 100f, 300f),
            pointer(2, 100f, 500f)
        )

        swipe(start, end)
        finishWithRemainingPointer(end)

        assertEquals(emptyList<MultitouchGestureHelper.Action>(), actions)
    }

    @Test
    fun installHidesZoomButtonsAndReturnsRefreshController() {
        val context = RuntimeEnvironment.getApplication()
        val refreshLayout = SwipeRefreshLayout(context)
        val container = DiagnosticFrameLayout(context)
        val webView = DiagnosticWebView(context)
        webView.id = R.id.webview
        refreshLayout.addView(
            container,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        container.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        var externalCalls = 0
        webView.setOnTouchListener { _, _ ->
            externalCalls += 1
            true
        }
        val webapp = mock<WebApp>()
        whenever(webapp.isRequestDesktop).thenReturn(false)
        whenever(webapp.isEnableZooming).thenReturn(true)

        val controller = WebViewGestureTouchHandler.install(
            webView,
            webapp,
            settings,
            { action -> actions += action }
        )

        assertNotNull(controller)
        assertFalse(webView.settings.displayZoomControls)

        val event = GestureMotionEvents.obtain(
            MotionEvent.ACTION_DOWN,
            listOf(MultitouchGestureHelper.Pointer(0, 10f, 10f))
        )
        try {
            webView.dispatchTouchEvent(event)
        } finally {
            event.recycle()
        }
        assertEquals(0, externalCalls)
    }
}
