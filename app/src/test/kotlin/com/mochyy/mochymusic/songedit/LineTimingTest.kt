package com.mochyy.mochymusic.songedit

import org.junit.Assert.assertEquals
import org.junit.Test

class LineTimingTest {
    @Test
    fun consecutiveTapsReplaceExistingTimesAndAdvanceToNextVerse() {
        val (first, cursor) = timeLyricLine("[00:01.20][02:03.45]Élite\n世界", 12, 61_005)
        assertEquals("[01:01.005]Élite\n世界", first)
        val (second, end) = timeLyricLine(first, cursor, 62_109)
        assertEquals("[01:01.005]Élite\n[01:02.109]世界", second)
        assertEquals(second.length, end)
    }

    @Test
    fun blankLineMovesForwardWithoutAddingAnEmptyCue() {
        val original = "a\n\nb"
        assertEquals(original to 3, timeLyricLine(original, 2, 20))
        assertEquals("[00:00.000]a\n\nb", timeLyricLine(original, 0, -1).first)
    }
}
