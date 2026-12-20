package com.sickrager.nativewebapp.helper

import kotlin.math.abs

/**
 * Erkennt horizontale Mehrfinger-Wischgesten ohne Android-Abhängigkeiten.
 *
 * Pointer werden über ihre stabile ID statt über ihren wechselnden Index
 * zugeordnet. Die Entscheidung verwendet Schwerpunkt, Span und Richtungs-
 * dominanz. Pinch-Bewegungen und mehrdeutige Gesten lösen keine Navigation aus.
 * Die Aktion wird erst beim finalen UP genau einmal zurückgegeben (refs #351).
 */
class MultitouchGestureHelper(private val threshold: Float) {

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
        val isThreeFingerMultitouch: Boolean
    )

    data class Pointer(val id: Int, val x: Float, val y: Float)

    private var startPointers: Map<Int, Pointer> = emptyMap()
    private var pendingSnapshot: GestureSnapshot? = null

    init {
        require(threshold > 0f) { "threshold must be positive" }
    }

    /** Setzt beim ersten Finger vollständig zurück. */
    fun onDown() {
        reset()
    }

    /**
     * Beginnt mit dem jeweiligen Pointer-Bestand eine neue Referenzmessung.
     * Ein zusätzlicher Finger ersetzt die Referenz, damit keine alten
     * Koordinaten in eine Drei-Finger-Geste hineinreichen.
     */
    fun onPointerDown(pointers: List<Pointer>) {
        reset()
        if (pointers.size < MIN_POINTER_COUNT) return
        val mapped = pointers.associateBy { it.id }
        if (mapped.size != pointers.size) return
        startPointers = mapped
    }

    /** Verwirft eine Geste, wenn ihre Pointer-Identität inkonsistent wird. */
    fun onMove(pointers: List<Pointer>) {
        if (startPointers.isEmpty() || pendingSnapshot != null) return
        if (!hasSamePointerIds(pointers)) reset()
    }

    /**
     * Friert die Entscheidung beim ersten POINTER_UP ein. Das Event enthält
     * den gehobenen Finger noch, sodass alle Koordinaten verfügbar bleiben.
     */
    fun onPointerUp(pointers: List<Pointer>, liftedPointerId: Int) {
        if (startPointers.isEmpty() || pendingSnapshot != null) return
        if (pointers.none { it.id == liftedPointerId } || !hasSamePointerIds(pointers)) {
            reset()
            return
        }
        pendingSnapshot = GestureGeometry.createSnapshot(startPointers, pointers)
        if (pendingSnapshot == null) reset()
    }

    /** Gibt höchstens eine Aktion zurück und setzt anschließend alles zurück. */
    fun onUp(settings: Settings): Action {
        val snapshot = pendingSnapshot
        reset()
        return classify(snapshot, settings)
    }

    /** Bricht die Geste ohne Aktion ab. */
    fun onCancel() {
        reset()
    }

    /** Löscht Referenz, eingefrorene Entscheidung und alle Gestenreste. */
    fun reset() {
        startPointers = emptyMap()
        pendingSnapshot = null
    }

    private fun hasSamePointerIds(pointers: List<Pointer>): Boolean {
        if (pointers.size != startPointers.size) return false
        val ids = pointers.map { it.id }.toSet()
        return ids.size == pointers.size && ids == startPointers.keys
    }

    private fun classify(snapshot: GestureSnapshot?, settings: Settings): Action {
        if (snapshot == null || !isHorizontalSwipe(snapshot)) return Action.NONE
        val swipeLeft = snapshot.deltaX < 0f
        return when {
            snapshot.pointerCount == THREE_FINGER_COUNT && settings.isThreeFingerMultitouch ->
                if (swipeLeft) Action.OPEN_PREDECESSOR else Action.OPEN_SUCCESSOR
            snapshot.pointerCount == TWO_FINGER_COUNT && settings.isTwoFingerMultitouch ->
                if (swipeLeft) Action.GO_FORWARD else Action.BACK
            snapshot.pointerCount == THREE_FINGER_COUNT && settings.isTwoFingerMultitouch ->
                if (swipeLeft) Action.GO_FORWARD else Action.BACK
            else -> Action.NONE
        }
    }

    private fun isHorizontalSwipe(snapshot: GestureSnapshot): Boolean {
        val horizontalDistance = abs(snapshot.deltaX)
        return when {
            horizontalDistance < threshold -> false
            horizontalDistance <= abs(snapshot.deltaY) * DIRECTION_DOMINANCE -> false
            !snapshot.directionsAgree -> false
            else -> !isPinch(snapshot)
        }
    }

    private fun isPinch(snapshot: GestureSnapshot): Boolean =
        snapshot.spanChange >= threshold * PINCH_SPAN_THRESHOLD_FACTOR &&
            snapshot.spanRatio >= PINCH_SPAN_RATIO

    companion object {
        /** Produktions-Schwellwert, von der Activity mit der Displaydichte multipliziert. */
        const val DEFAULT_THRESHOLD_DP = 64f
        private const val MIN_POINTER_COUNT = 2
        private const val TWO_FINGER_COUNT = 2
        private const val THREE_FINGER_COUNT = 3
        private const val DIRECTION_DOMINANCE = 1.5f
        private const val PINCH_SPAN_THRESHOLD_FACTOR = 0.5f
        private const val PINCH_SPAN_RATIO = 0.20f
    }
}
