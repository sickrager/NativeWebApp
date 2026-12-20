package com.sickrager.nativewebapp.helper

import android.view.MotionEvent
import android.view.ViewConfiguration
import android.webkit.WebView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlin.math.abs

/** Kapselt Ein-Finger-Pull-to-Refresh und dessen Sicherheits-Gates (refs #351). */
class WebViewRefreshController internal constructor(
    private val layout: SwipeRefreshLayout,
    private val webViewProvider: () -> WebView?,
    private val enabledProvider: () -> Boolean,
    private val onRefresh: () -> Unit
) {

    private var multiTouchActive = false
    private var refreshInFlight = false
    private var refreshStartAllowed = false
    private var activePointerId = INVALID_POINTER
    private var startX = 0f
    private var startY = 0f
    private val touchSlop = ViewConfiguration.get(layout.context).scaledTouchSlop

    init {
        layout.setOnChildScrollUpCallback { _, _ -> !refreshAllowed() }
        layout.setOnRefreshListener { onRefreshRequested() }
    }

    /** Sperrt Refresh während Mehrfinger-Gesten, ohne einen laufenden Reload freizugeben. */
    fun onMultiTouchChanged(active: Boolean) {
        if (multiTouchActive == active) return
        multiTouchActive = active
        if (active) layout.isRefreshing = false
    }

    /** Beendet Anzeige und Einmal-Sperre nach Seitenende, Fehler oder Progress 100. */
    fun stopRefreshing() {
        refreshInFlight = false
        layout.isRefreshing = false
    }

    /** Führt höchstens einen Reload je ausgelöstem Refresh aus. */
    internal fun onRefreshRequested() {
        if (refreshInFlight) return
        if (!refreshAllowed()) {
            stopRefreshing()
            return
        }
        refreshInFlight = true
        onRefresh()
    }

    /**
     * Beobachtet die bereits dispatchten Ereignisse und gibt das Parent erst
     * bei einer eindeutigen Abwärtsbewegung frei. Die Referenz wird beim DOWN
     * gesetzt; jeder zusätzliche Finger invalidiert sie bis zum nächsten DOWN.
     */
    internal fun onGestureEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointerId = event.getPointerId(0)
                startX = event.getX(0)
                startY = event.getY(0)
                refreshStartAllowed = refreshAllowed()
            }
            MotionEvent.ACTION_MOVE -> return shouldAllowRefreshParent(event)
            MotionEvent.ACTION_POINTER_DOWN,
            MotionEvent.ACTION_POINTER_UP,
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> resetGesture()
        }
        return false
    }

    private fun shouldAllowRefreshParent(event: MotionEvent): Boolean {
        val pointerIndex = event.findPointerIndex(activePointerId)
        val contextAllowed = refreshStartAllowed && activePointerId != INVALID_POINTER &&
            event.pointerCount == 1
        if (!contextAllowed || pointerIndex < 0 || !refreshAllowed()) return false
        val deltaX = event.getX(pointerIndex) - startX
        val deltaY = event.getY(pointerIndex) - startY
        return deltaY > touchSlop && deltaY > abs(deltaX)
    }

    private fun resetGesture() {
        refreshStartAllowed = false
        activePointerId = INVALID_POINTER
    }

    private fun refreshAllowed(): Boolean {
        val webView = webViewProvider()
        return webView != null && !refreshInFlight && canRefresh(
            enabled = enabledProvider(),
            multiTouchActive = multiTouchActive,
            scrollY = webView.scrollY,
            canScrollUp = webView.canScrollVertically(-1)
        )
    }

    companion object {
        private const val INVALID_POINTER = -1

        /** Verbindet Layout, Container und die aktive WebView generator-sicher. */
        fun install(
            layout: SwipeRefreshLayout,
            container: DiagnosticFrameLayout,
            webViewProvider: () -> WebView?,
            enabledProvider: () -> Boolean,
            onRefresh: () -> Unit
        ): WebViewRefreshController {
            val controller = WebViewRefreshController(
                layout,
                webViewProvider,
                enabledProvider,
                onRefresh
            )
            container.setMultiTouchListener(controller::onMultiTouchChanged)
            container.setRefreshGestureHandler(controller::onGestureEvent)
            return controller
        }

        /** Reine Gate-Entscheidung für hermetische Tests. */
        internal fun canRefresh(
            enabled: Boolean,
            multiTouchActive: Boolean,
            scrollY: Int,
            canScrollUp: Boolean
        ): Boolean = refreshContextAllowed(enabled, multiTouchActive) &&
            webViewAtTop(scrollY, canScrollUp)

        private fun refreshContextAllowed(enabled: Boolean, multiTouchActive: Boolean): Boolean =
            enabled && !multiTouchActive

        private fun webViewAtTop(scrollY: Int, canScrollUp: Boolean): Boolean =
            scrollY <= 0 && !canScrollUp
    }
}
