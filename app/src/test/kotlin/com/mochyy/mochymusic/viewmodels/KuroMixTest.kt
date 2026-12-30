package com.mochyy.mochymusic.viewmodels

import com.mochyy.mochymusic.db.entities.ArtistEntity
import com.mochyy.mochymusic.db.entities.Song
import com.mochyy.mochymusic.db.entities.SongEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class KuroMixTest {
    private val day = LocalDate.of(2026, 12, 1)
    private fun song(index: Int): Song {
        val id = index.toString()
        val artist = if (index % 4 == 1) "recent" else id
        return Song(
            SongEntity(id, id, liked = index % 4 == 2, totalPlayTime = if (index % 4 == 0) 0L else 5000L),
            listOf(ArtistEntity(artist, artist)),
        )
    }

    @Test
    fun balancesDiscoveriesWithFamiliarSongsWithoutReplayingRecentIds() {
        val library = (0..150).map(::song)
        val recent = library.take(4)
        val mix = kuroMix(library, recent, day)
        assertEquals(32, mix.distinctBy { it.id }.size)
        assertTrue(mix.any { it.song.liked })
        assertTrue(mix.any { it.artists.first().id == "recent" })
        assertTrue(mix.any { it.song.totalPlayTime == 0L })
        assertFalse(mix.any { it in recent })
        assertEquals(mix, kuroMix(library, recent, day))
        assertNotEquals(mix, kuroMix(library, recent, day.plusDays(1)))
    }

    @Test
    fun fallsBackToRecentSongsOnlyIfTheyBelongToTheSuppliedLibrary() {
        val allowed = song(1)
        val recent = listOf(allowed, song(2))
        assertEquals(listOf(allowed), kuroMix(listOf(allowed), recent, day))
        assertTrue(kuroMix(emptyList(), recent, day).isEmpty())
    }
}
