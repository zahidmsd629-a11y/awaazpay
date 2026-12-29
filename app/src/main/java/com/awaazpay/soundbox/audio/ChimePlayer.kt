package com.awaazpay.soundbox.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates a crisp, pleasant dual-note digital soundbox chime completely offline
 * (no external audio assets required).
 */
object ChimePlayer {
    private const val SAMPLE_RATE = 24_000

    fun playPaymentChime(isIncoming: Boolean = true) {
        runCatching {
            val freqs = if (isIncoming) doubleArrayOf(880.0, 1318.51) else doubleArrayOf(659.25, 493.88)
            val noteSamples = (SAMPLE_RATE * 0.14).toInt()
            val gapSamples = (SAMPLE_RATE * 0.03).toInt()
            val totalSamples = noteSamples * 2 + gapSamples
            val pcm = ShortArray(totalSamples)

            var offset = 0
            for (freq in freqs) {
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val env = (1.0 - exp(-i / 120.0)) * exp(-t * 14.0)
                    val sample = (sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)) * env * 0.45
                    pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += noteSamples + gapSamples
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(360)
            track.stop()
            track.release()
        }
    }
}
