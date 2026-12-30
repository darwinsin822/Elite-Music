package com.mochyy.mochymusic.viewmodels

import com.mochyy.mochymusic.db.entities.Song
import java.time.LocalDate
import kotlin.random.Random

/** Rotate picks daily, weaving discoveries and familiar artists between favourites. */
internal fun kuroMix(library: List<Song>, recent: List<Song>, day: LocalDate = LocalDate.now()): List<Song> {
    val recentIds = recent.mapTo(hashSetOf()) { it.id }
    val artists = recent.flatMap { it.artists }.mapTo(hashSetOf()) { it.id }
    val pools = List(4) { mutableListOf<Song>() }
    val seed = Random(day.toEpochDay())
    val picks = LinkedHashMap<String, Song>(40)
    for (song in library) {
        if (song.id in recentIds) continue
        val bucket = when {
            song.song.totalPlayTime == 0L -> 0
            song.artists.any { it.id in artists } -> 1
            song.song.liked -> 2
            else -> 3
        }
        pools[bucket].add(song)
    }
    // Draw without replacement. Only shuffle the part of a large library we actually use.
    while (picks.size < 32 && pools.any { it.isNotEmpty() }) {
        for (pool in pools) {
            if (pool.isEmpty()) continue
            val index = seed.nextInt(pool.size)
            val pick = pool[index]
            pool[index] = pool.last()
            pool.removeAt(pool.lastIndex)
            picks[pick.id] = pick
            if (picks.size == 32) break
        }
    }
    if (picks.size < 32) {
        library.asSequence().filter { it.id in recentIds }.take(32 - picks.size).forEach { picks[it.id] = it }
    }
    return picks.values.toList()
}
