
package com.sickrager.nativewebapp.helper

import kotlin.math.abs

/**
 * Entscheidungslogik der Mehrfinger-Gesten aus WebViewActivity (refs #249,
 * Teil 2). Die Klasse kapselt den Zustand des früheren anonymen
 * OnTouchListener (Modus sowie Start-/Stoppkoordinaten) und liefert je Geste
 * eine Aktion plus die Information, ob das Event konsumiert wurde. Sie ist
 * bewusst frei von Android-Abhängigkeiten, damit die Entscheidungen hermetisch
 * per JVM-Test prüfbar sind; die Ausführung der Aktionen bleibt in der
 * Activity.
 *
 * Verhaltensneutral gegenüber dem ursprünglichen Listener, einschliesslich
 * seiner Eigenheiten: Die Stoppkoordinaten werden nur während eines aktiven
 * Swipes aktualisiert, ein neuer Pointer-Down setzt sie nicht zurück, und der
 * Fall-through im Pointer-Up-Zweig des urspruenglichen Java-switch ist
 * wirkungslos, weil der Modus dort bereits auf NONE steht.
 */
class MultitouchGestureHelper(private val threshold: Float = DEFAULT_THRESHOLD) {

    enum class Action {
        NONE,
        OPEN_PREDECESSOR,
        OPEN_SUCCESSOR,
        GO_FORWARD,
        BACK,
        RELOAD
    }

    data class Settings(
        val isTwoFingerMultitouch: Boolean,
        val isThreeFingerMultitouch: Boolean,
        val isMultitouchReload: Boolean
    )

    data class Result(val consumed: Boolean, val action: Action = Action.NONE)

    private enum class Mode { NONE, SWIPE }

    private var mode = Mode.NONE
    private var startX = 0f
    private var stopX = 0f
    private var startY = 0f
    private var stopY = 0f

    /** Zweiter Finger aufgesetzt: Swipe-Modus starten und Startpunkt merken. */
    fun onPointerDown(x: Float, y: Float): Result {
        mode = Mode.SWIPE
        startX = x
        startY = y
        return Result(consumed = true)
    }

    /** Bewegung: Stoppkoordinaten nur im Swipe-Modus fortschreiben. */
    fun onMove(x: Float, y: Float): Result {
        if (mode == Mode.SWIPE) {
            stopX = x
            stopY = y
        }
        return Result(consumed = false)
    }

    /**
     * Finger gehoben: über die gespeicherten Koordinaten entscheiden.
     * Horizontale Wischbewegungen haben Vorrang vor dem Reload.
     */
    fun onPointerUp(pointerCount: Int, settings: Settings): Result {
        mode = Mode.NONE
        var result = Result(consumed = false)
        if (abs(startX - stopX) > threshold) {
            result = if (startX > stopX) {
                when {
                    pointerCount == THREE_FINGER_POINTER_COUNT && settings.isThreeFingerMultitouch ->
                        Result(consumed = true, action = Action.OPEN_PREDECESSOR)
                    settings.isTwoFingerMultitouch ->
                        Result(consumed = true, action = Action.GO_FORWARD)
                    else -> Result(consumed = true)
                }
            } else {
                when {
                    pointerCount == THREE_FINGER_POINTER_COUNT && settings.isThreeFingerMultitouch ->
                        Result(consumed = true, action = Action.OPEN_SUCCESSOR)
                    settings.isTwoFingerMultitouch ->
                        Result(consumed = true, action = Action.BACK)
                    else -> Result(consumed = true)
                }
            }
        } else if (settings.isMultitouchReload && abs(startY - stopY) > threshold) {
            result = if (stopY > startY) {
                Result(consumed = true, action = Action.RELOAD)
            } else {
                Result(consumed = true)
            }
        }
        return result
    }

    companion object {
        /** Entspricht dem frueheren TRESHOLD der Activity (100 px). */
        const val DEFAULT_THRESHOLD = 100f
        /** Entspricht der Zeigerzahl drei des ursprünglichen Listeners. */
        private const val THREE_FINGER_POINTER_COUNT = 3
    }
}
