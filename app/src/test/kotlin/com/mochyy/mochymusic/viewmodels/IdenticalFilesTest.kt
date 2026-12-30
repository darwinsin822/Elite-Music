package com.mochyy.mochymusic.viewmodels

import org.junit.Assert.assertEquals
import org.junit.Test

class IdenticalFilesTest {
    @Test
    fun unknownLengthCanMatchKnownLengthButTruncatedReadsAndEqualSizesAreNotEnough() {
        val inputs = mapOf("one" to "abc", "two" to "abc", "other" to "xyz", "short" to "ab")
        val result = identicalFiles(
            files = inputs.keys + "revoked",
            length = { if (it == "two") -1L else 3L },
            open = { (inputs[it] ?: throw SecurityException()).byteInputStream() },
            checkActive = {},
        )
        assertEquals(listOf("one", "two") to 2, result)
    }

    @Test
    fun distinctSizesDoNotRequireOpeningAudioStreams() {
        val result = identicalFiles(setOf(1L, 2L), { it }, { error("Unexpected full read") }, {})
        assertEquals(emptyList<Long>() to 0, result)
    }
}
