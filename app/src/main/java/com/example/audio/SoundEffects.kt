package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural sound effects synthesizer using PCM AudioTrack.
 * No bundled MP3 assets required and safely ignores devices without audio output.
 */
class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    var enabled: Boolean = true

    fun playTap() = playNotes(listOf(Tone(280.0, 55, 0.14)))

    fun playPickup() = playNotes(
        listOf(
            Tone(523.25, 90, 0.22),
            Tone(783.99, 150, 0.25)
        )
    )

    fun playUnlock() = playNotes(
        listOf(
            Tone(392.0, 95, 0.22),
            Tone(523.25, 110, 0.24),
            Tone(659.25, 210, 0.26)
        )
    )

    fun playDoor() = playNotes(
        listOf(
            Tone(140.0, 120, 0.26),
            Tone(190.0, 160, 0.18)
        )
    )

    fun playLanternLight() = playNotes(
        listOf(
            Tone(330.0, 100, 0.18),
            Tone(494.0, 140, 0.22),
            Tone(659.25, 240, 0.20)
        )
    )

    fun playClickMechanical() = playNotes(listOf(Tone(440.0, 40, 0.16)))

    fun playError() = playNotes(
        listOf(
            Tone(220.0, 110, 0.20),
            Tone(175.0, 160, 0.20)
        )
    )

    fun playVictory() = playNotes(
        listOf(
            Tone(523.25, 140, 0.24),
            Tone(659.25, 140, 0.24),
            Tone(783.99, 160, 0.26),
            Tone(1046.5, 420, 0.30)
        )
    )

    private data class Tone(val frequencyHz: Double, val durationMs: Int, val volume: Double)

    private fun playNotes(tones: List<Tone>) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val totalSamples = tones.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0

                for (tone in tones) {
                    val count = (sampleRate * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i / (sampleRate * 0.008)).coerceIn(0.0, 1.0)
                        val decay = exp(-4.8 * (i.toDouble() / count))
                        val env = attack * decay
                        val wave = sin(2.0 * PI * tone.frequencyHz * t) +
                            0.25 * sin(4.0 * PI * tone.frequencyHz * t)
                        val sample = (wave * env * tone.volume * Short.MAX_VALUE * 0.8)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val sleepMs = tones.sumOf { it.durationMs }.toLong() + 120L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
