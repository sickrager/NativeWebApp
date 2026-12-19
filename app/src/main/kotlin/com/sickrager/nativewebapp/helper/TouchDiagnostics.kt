package com.sickrager.nativewebapp.helper

import android.app.Application
import android.os.Process
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.webkit.WebView
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.util.App
import com.sickrager.nativewebapp.util.DiagnosticLog
import java.util.concurrent.atomic.AtomicLong

/** Prozesslokale Messkette für Touch-Ereignisse (refs #339). */
object TouchDiagnostics {

    data class ZoomState(
        val enabled: Boolean,
        val support: Boolean,
        val builtInControls: Boolean,
        val displayControls: Boolean
    )

    data class ListenerRegistration(
        val view: View,
        val viewName: String,
        val desktop: Boolean,
        val settings: GlobalSettings,
        val zoom: ZoomState
    )

    private val sequence = AtomicLong()
    private val moveBuffer = GestureTraceBuffer()
    private val pid = Process.myPid()
    private val processName = Application.getProcessName() ?: "unknown"

    @Volatile
    private var activeGestureId: String? = null

    @Volatile
    private var activeOwner = "unknown"

    @Volatile
    private var lastActionGestureId: String? = null

    /** Protokolliert den Activity-Eingang und eröffnet bei ACTION_DOWN eine Gestenakte. */
    fun beforeActivityDispatch(event: MotionEvent, host: Any, details: String) {
        if (event.action and MotionEvent.ACTION_MASK == MotionEvent.ACTION_DOWN) {
            flushMoves("newDown")
            activeGestureId = TouchEventFormatter.gestureId(event)
            activeOwner = TouchEventFormatter.ownerId(host)
            lastActionGestureId = null
            logMarker("Gesture.start", currentGestureId(), activeOwner, "downTime=${event.downTime}")
        }
        logEvent("Activity.dispatch", event, host, details)
    }

    /** Protokolliert das unveränderte Dispatch-Ergebnis und schließt UP/CANCEL ab. */
    fun afterActivityDispatch(event: MotionEvent, host: Any, handled: Boolean): Boolean {
        logEvent("Activity.result", event, host, "handled=$handled")
        val action = event.action and MotionEvent.ACTION_MASK
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            flushMoves("endAction=$action")
            logMarker(
                "Gesture.end", currentGestureId(), TouchEventFormatter.ownerId(host), "action=$action"
            )
        }
        return handled
    }

    /** Erfasst alle Pointer; Moves werden gruppiert, andere Aktionen sofort geschrieben. */
    fun logEvent(source: String, event: MotionEvent, host: Any, details: String = ""): MotionEvent {
        if (!diagnosticsEnabled()) return event
        val gestureId = TouchEventFormatter.gestureId(event)
        val owner = TouchEventFormatter.ownerId(host)
        activeGestureId = gestureId
        activeOwner = owner
        val eventSequence = sequence.incrementAndGet()
        val action = event.action and MotionEvent.ACTION_MASK
        val pointers = TouchEventFormatter.pointers(event)
        if (action == MotionEvent.ACTION_MOVE) {
            moveBuffer.add(
                GestureTraceBuffer.Move(
                    GestureTraceBuffer.GroupKey(gestureId, source, owner),
                    eventSequence,
                    event.eventTime,
                    pointers,
                    details
                )
            )
        } else {
            val suffix = if (details.isEmpty()) "" else " $details"
            DiagnosticLog.i(
                "Gesten",
                "seq=$eventSequence gesture=$gestureId pid=$pid process=$processName " +
                    "owner=$owner station=$source down=${event.downTime} time=${event.eventTime} " +
                    "action=$action index=${event.actionIndex} finger=${event.pointerCount} " +
                    "pointers=$pointers$suffix"
            )
        }
        return event
    }

    /** Schreiben einer prozesslokalen Sequenzmarke ohne MotionEvent. */
    fun logMarker(station: String, gestureId: String, owner: String, details: String = "") {
        if (!diagnosticsEnabled()) return
        val suffix = if (details.isEmpty()) "" else " $details"
        DiagnosticLog.i(
            "Gesten",
            "seq=${sequence.incrementAndGet()} gesture=$gestureId pid=$pid process=$processName " +
                "owner=$owner station=$station time=${SystemClock.uptimeMillis()}$suffix"
        )
    }

    /** Verknüpft eine ausgeführte Aktion mit der gegenwärtigen Geste. */
    fun logAction(
        host: Any,
        action: MultitouchGestureHelper.Action,
        stage: String,
        details: String = ""
    ) {
        if (!diagnosticsEnabled()) return
        val gestureId = currentGestureId()
        lastActionGestureId = gestureId
        logMarker("Action.$action.$stage", gestureId, TouchEventFormatter.ownerId(host), details)
    }

    /** Die letzte Geste ist nur Kontext und beweist keine Ursache des Ladevorgangs. */
    fun logPageLoad(station: String, view: View, url: String) {
        val actionGesture = lastActionGestureId ?: "none"
        logMarker(
            station,
            currentGestureId(),
            TouchEventFormatter.ownerId(view),
            "url=$url lastActionGesture=$actionGesture correlation=contextOnly"
        )
    }

    /** Erfasst View-, Einstellungs-, Zoom- und WebView-Anbieter-Kontext. */
    fun logListenerRegistration(registration: ListenerRegistration) {
        if (!diagnosticsEnabled()) return
        val view = registration.view
        val provider = try {
            WebView.getCurrentWebViewPackage()
        } catch (ignored: RuntimeException) {
            null
        }
        val zoom = registration.zoom
        val settings = registration.settings
        logMarker(
            "Listener.registration",
            "none",
            TouchEventFormatter.ownerId(view),
            "view=${registration.viewName} visibility=${view.visibility} shown=${view.isShown} " +
                "bounds=${view.left},${view.top},${view.right},${view.bottom} " +
                "size=${view.width}x${view.height} desktop=${registration.desktop} " +
                "zoomSetting=${zoom.enabled} supportZoom=${zoom.support} " +
                "builtInZoom=${zoom.builtInControls} displayZoom=${zoom.displayControls} " +
                "twoFinger=${settings.isTwoFingerMultitouch} " +
                "threeFinger=${settings.isThreeFingerMultitouch} " +
                "reload=${settings.isMultitouchReload} " +
                "provider=${provider?.packageName ?: "unknown"} " +
                "providerVersion=${provider?.versionName ?: "unknown"} " +
                "providerCode=${provider?.longVersionCode ?: "unknown"}"
        )
    }

    fun logWindowFocus(hasFocus: Boolean, host: Any) {
        logMarker(
            "Window.focus", currentGestureId(), TouchEventFormatter.ownerId(host), "hasFocus=$hasFocus"
        )
    }

    private fun currentGestureId(): String = activeGestureId ?: "none"

    /** Schreibt zusammengefasste Moves und einen sichtbaren Verwerfzähler. */
    private fun flushMoves(reason: String) {
        val result = moveBuffer.drain()
        result.summaries.forEach { summary ->
            val key = summary.key
            val first = summary.first
            val last = summary.last
            val suffix = if (last.details.isEmpty()) "" else " ${last.details}"
            logMarker(
                "MoveSummary",
                key.gestureId,
                key.owner,
                "station=${key.station} count=${summary.count} " +
                    "firstSeq=${first.sequence} lastSeq=${last.sequence} " +
                    "firstTime=${first.eventTime} lastTime=${last.eventTime} " +
                    "firstPointers=${first.pointers} lastPointers=${last.pointers} " +
                    "reason=$reason$suffix"
            )
        }
        if (result.dropped > 0) {
            logMarker(
                "MoveDrops", currentGestureId(), activeOwner,
                "dropped=${result.dropped} reason=$reason"
            )
        }
    }

    private fun diagnosticsEnabled(): Boolean =
        App.getAppContext()?.let { DiagnosticLog.isEnabled(it) } == true
}
