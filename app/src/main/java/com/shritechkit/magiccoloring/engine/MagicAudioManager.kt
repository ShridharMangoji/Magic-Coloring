package com.shritechkit.magiccoloring.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Gentle, 100% offline child-friendly sound synthesizer & optional voice guidance manager.
 * Respects Parent Zone sound effects, volume, mute, and voice guidance controls.
 */
class MagicAudioManager(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    @Volatile var soundEnabled: Boolean = true
    @Volatile var voiceEnabled: Boolean = true
    @Volatile var isMuted: Boolean = false
    @Volatile var volume: Float = 0.75f

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.US
                    tts?.setPitch(1.15f)
                    tts?.setSpeechRate(0.95f)
                    ttsReady = true
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun speakGuidance(message: String) {
        if (isMuted || !voiceEnabled || !ttsReady) return
        try {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "magic_guide")
        } catch (_: Exception) {
            // Safe fallback on headless test devices
        }
    }

    fun playFillPop() = playNotes(doubleArrayOf(523.25, 659.25), 75)
    fun playBrushSoft() = playNotes(doubleArrayOf(440.0), 45)
    fun playCrayonScratch() = playNotes(doubleArrayOf(349.23, 392.0), 45)
    fun playGlitterSparkle() = playNotes(doubleArrayOf(783.99, 1046.5, 1318.5), 70)
    fun playStickerPlop() = playNotes(doubleArrayOf(587.33, 880.0), 65)
    fun playSaveChime() = playNotes(doubleArrayOf(523.25, 659.25, 783.99), 90)
    fun playCelebrationFanfare() = playNotes(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 115)

    private fun playNotes(frequencies: DoubleArray, noteMs: Int) {
        if (isMuted || !soundEnabled || volume <= 0.01f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val samplesPerNote = (sampleRate * noteMs) / 1000
                val totalSamples = samplesPerNote * frequencies.size
                val buffer = ShortArray(totalSamples)
                val amp = (volume * 0.25f).coerceIn(0.02f, 0.30f)

                frequencies.forEachIndexed { idx, freq ->
                    val offset = idx * samplesPerNote
                    for (i in 0 until samplesPerNote) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * 14.0) * (if (i < 120) i / 120.0 else 1.0)
                        val wave = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                        buffer[offset + i] = (wave * env * amp * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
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
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay((noteMs * frequencies.size + 80).toLong())
                track.release()
            } catch (_: Exception) {
                // Gracefully ignore audio errors on test/virtual environments
            }
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
