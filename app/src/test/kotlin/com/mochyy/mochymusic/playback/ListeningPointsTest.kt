package com.mochyy.mochymusic.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ListeningPointsTest {
    @Test
    fun rejectsReversedAndUnreachableLoops() {
        val a = ListeningLoop("song", 4000)
        assertNull(a.finish(3999, 9000))
        assertNull(a.finish(4010, 9000))
        assertNull(a.finish(9000, 9000))
        assertEquals(5800L, a.finish(5800, 9000)?.end)
        assertNull(a.end)
    }

    @Test
    fun bookmarksSurviveRoundingRepeatedTapsAndMalformedRestores() {
        val raw = ListeningPoints.add("8500,invalid,-1,8500", 1210)
        assertEquals(listOf(1210L, 8500L), ListeningPoints.decode(ListeningPoints.add(raw, 1550)))
        val full = (1..32).joinToString(",") { (it * 1000L).toString() }
        assertEquals(full, ListeningPoints.add(full, 0))
    }
}
