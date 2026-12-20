package com.sickrager.nativewebapp.helper

import kotlin.math.abs
import kotlin.math.hypot

/** Reine Schwerpunkt- und Span-Berechnung über stabile Pointer-IDs. */
internal object GestureGeometry {

    private data class Point(val x: Float, val y: Float)

    fun createSnapshot(
        startPointers: Map<Int, MultitouchGestureHelper.Pointer>,
        endPointers: List<MultitouchGestureHelper.Pointer>
    ): GestureSnapshot? {
        if (startPointers.size < MIN_POINTER_COUNT) return null
        val startCenter = centroid(startPointers.values)
        val endCenter = centroid(endPointers)
        val deltaX = endCenter.x - startCenter.x
        val deltaY = endCenter.y - startCenter.y
        val directionsAgree = endPointers.all { end ->
            val start = startPointers.getValue(end.id)
            (end.x - start.x) * deltaX > 0f
        }
        val startSpan = span(startPointers.values)
        val endSpan = span(endPointers)
        val spanChange = abs(endSpan - startSpan)
        val spanRatio = spanChange / maxOf(startSpan, endSpan, MIN_SPAN)
        return GestureSnapshot(
            pointerCount = startPointers.size,
            deltaX = deltaX,
            deltaY = deltaY,
            spanChange = spanChange,
            spanRatio = spanRatio,
            directionsAgree = directionsAgree
        )
    }

    private fun centroid(pointers: Collection<MultitouchGestureHelper.Pointer>): Point {
        val sumX = pointers.sumOf { it.x.toDouble() }
        val sumY = pointers.sumOf { it.y.toDouble() }
        return Point((sumX / pointers.size).toFloat(), (sumY / pointers.size).toFloat())
    }

    private fun span(pointers: Collection<MultitouchGestureHelper.Pointer>): Float {
        val values = pointers.toList()
        var maximum = 0f
        for (first in values.indices) {
            for (second in first + 1 until values.size) {
                val deltaX = values[second].x - values[first].x
                val deltaY = values[second].y - values[first].y
                maximum = maxOf(maximum, hypot(deltaX, deltaY))
            }
        }
        return maximum
    }

    private const val MIN_POINTER_COUNT = 2
    private const val MIN_SPAN = 1f
}

/** Eingefrorene Messwerte einer Mehrfinger-Geste (refs #351). */
internal data class GestureSnapshot(
    val pointerCount: Int,
    val deltaX: Float,
    val deltaY: Float,
    val spanChange: Float,
    val spanRatio: Float,
    val directionsAgree: Boolean
)
