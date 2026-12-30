package com.mochyy.mochymusic.playback.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer

@Suppress("DEPRECATION")
class OutputLeadInTest {
    private val format = AudioProcessor.AudioFormat(48_000, 2, C.ENCODING_PCM_16BIT)
    private val frame = byteArrayOf(1, 2, 3, 4)

    @Test
    fun primesStereoOutputOnceWithoutPaddingSeeksOrGaplessTracks() {
        val output = OutputLeadIn { 100 }
        fun feed(): ByteArray {
            output.queueInput(ByteBuffer.wrap(frame))
            val bytes = output.output
            return ByteArray(bytes.remaining()).also { bytes.get(it) }
        }
        assertEquals(format, output.configure(format))
        output.flush()
        assertArrayEquals(ByteArray(4800 * 4) + frame, feed())
        assertArrayEquals(frame, feed())
        output.flush()
        assertArrayEquals(frame, feed())
        assertEquals(AudioProcessor.AudioFormat.NOT_SET, output.configure(format))
        output.reset()
        output.configure(format)
        output.flush()
        assertArrayEquals(ByteArray(4800 * 4) + frame, feed())
    }

    @Test
    fun bypassesDefaultAndNonPcm16Outputs() {
        assertEquals(AudioProcessor.AudioFormat.NOT_SET, OutputLeadIn { 0 }.configure(format))
        val floating = AudioProcessor.AudioFormat(96_000, 2, C.ENCODING_PCM_FLOAT)
        assertEquals(AudioProcessor.AudioFormat.NOT_SET, OutputLeadIn { 500 }.configure(floating))
    }
}
