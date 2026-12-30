package com.mochyy.mochymusic.playback.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer

/** Prime a newly opened PCM output once. Seeking and gapless transitions do not rearm it. */
@UnstableApi
internal class OutputLeadIn(private val durationMs: () -> Int) : BaseAudioProcessor() {
    private var started = false
    private var silenceBytes = 0

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val ms = durationMs().coerceIn(0, 500)
        if (started || ms == 0 || inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        silenceBytes = (inputAudioFormat.sampleRate.toLong() * ms / 1000 * inputAudioFormat.bytesPerFrame).toInt()
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (!inputBuffer.hasRemaining()) return
        val padding = if (started) 0 else silenceBytes
        started = true
        val output = replaceOutputBuffer(padding + inputBuffer.remaining())
        if (padding > 0) output.put(ByteArray(padding))
        output.put(inputBuffer).flip()
    }

    override fun onReset() {
        started = false
        silenceBytes = 0
    }
}
