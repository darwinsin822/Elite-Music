package com.mochyy.mochymusic.playback

/** Milliseconds are relative to one queue item, never to the whole timeline. */
internal data class ListeningLoop(val song: String, val start: Long, val end: Long? = null) {
    fun finish(position: Long, duration: Long): ListeningLoop? {
        if (position - start < 500L || (duration > 0 && position >= duration)) return null
        return copy(end = position)
    }
}

internal object ListeningPoints {
    const val Limit = 32

    fun decode(raw: String): List<Long> = raw.splitToSequence(',')
        .mapNotNull { it.toLongOrNull() }
        .filter { it >= 0 }
        .distinct()
        .take(Limit)
        .sorted()
        .toList()

    fun add(raw: String, position: Long): String {
        val points = decode(raw)
        if (position < 0 || points.size == Limit || points.any { it / 1000 == position / 1000 }) return raw
        return (points + position).sorted().joinToString(",")
    }
}
