package com.sickrager.nativewebapp.helper

/**
 * Begrenzter, prozesslokaler Puffer für ACTION_MOVE-Diagnosedaten.
 *
 * Die Klasse enthält bewusst keine Android-Abhängigkeiten. Bewegungen werden
 * nach Geste, Station und View gruppiert, damit die Protokollierung nicht bei
 * jedem Bewegungsereignis synchron in die gemeinsame Datei schreiben muss.
 */
class GestureTraceBuffer(private val capacity: Int = DEFAULT_CAPACITY) {

    data class GroupKey(val gestureId: String, val station: String, val owner: String)

    data class Move(
        val key: GroupKey,
        val sequence: Long,
        val eventTime: Long,
        val pointers: String,
        val details: String
    )

    data class Summary(val key: GroupKey, val first: Move, val last: Move, val count: Int)

    data class DrainResult(val summaries: List<Summary>, val dropped: Long)

    private val moves = mutableListOf<Move>()
    private var droppedMoves = 0L

    init {
        require(capacity > 0) { "Die Pufferkapazität muss positiv sein." }
    }

    @Synchronized
    fun add(move: Move) {
        if (moves.size >= capacity) {
            droppedMoves++
        } else {
            moves.add(move)
        }
    }

    /** Liefert alle gruppierten Zusammenfassungen und leert den Puffer. */
    @Synchronized
    fun drain(): DrainResult {
        val summaries = moves.groupBy { it.key }.map { (key, group) ->
            Summary(key, group.first(), group.last(), group.size)
        }
        val result = DrainResult(summaries, droppedMoves)
        moves.clear()
        droppedMoves = 0
        return result
    }

    @Synchronized
    fun size(): Int = moves.size

    companion object {
        /** Begrenzt den Speicherbedarf auf wenige Hundert Kilobyte pro Prozess. */
        const val DEFAULT_CAPACITY = 2048
    }
}
