package com.focusflight.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.random.Random

/**
 * Generates a realistic, soft airplane cabin white/pink-noise drone using AudioTrack.
 * Zero external MP3 files required.
 */
class CabinSoundPlayer {
    @Volatile
    private var isPlaying = false
    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    fun start() {
        if (isPlaying) return
        isPlaying = true

        val sampleRate = 22050
        val minBuffer = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuffer)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        audioThread = thread(start = true, name = "CabinSoundThread") {
            val buffer = ShortArray(2048)
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            while (isPlaying) {
                for (i in buffer.indices) {
                    val white = Random.nextDouble(-1.0, 1.0)
                    // Simple low-pass pink noise approximation for deep cabin hum
                    b0 = 0.997 * b0 + white * 0.029
                    b1 = 0.985 * b1 + white * 0.032
                    b2 = 0.950 * b2 + white * 0.048
                    val sample = ((b0 + b1 + b2 + white * 0.008) * 9000.0)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = sample.toShort()
                }
                track.write(buffer, 0, buffer.size)
            }
        }
    }

    fun stop() {
        isPlaying = false
        try {
            audioThread?.join(200)
        } catch (_: InterruptedException) {
        }
        audioThread = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }
}
