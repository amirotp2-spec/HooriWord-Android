package ir.hoorivazheh.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffects(private val context: Context) {
    private val pentatonic = doubleArrayOf(392.0, 440.0, 523.25, 587.33, 659.25, 783.99, 880.0)

    fun playTileSelect(stepIndex: Int, enabled: Boolean) {
        if (!enabled) return
        val freq = pentatonic[stepIndex.coerceIn(0, pentatonic.lastIndex)]
        playNotes(listOf(Note(freq, 95, 0.22)))
    }

    fun playWordSuccess(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                Note(523.25, 110, 0.25),
                Note(659.25, 110, 0.25),
                Note(783.99, 180, 0.28),
            )
        )
    }

    fun playBonusWord(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                Note(659.25, 95, 0.22),
                Note(880.0, 165, 0.24),
            )
        )
    }

    fun playWordError(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                Note(210.0, 110, 0.22),
                Note(175.0, 140, 0.18),
            )
        )
    }

    fun playAlreadyFound(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(Note(349.23, 85, 0.16), Note(329.63, 100, 0.14)))
    }

    fun playHintReveal(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(Note(587.33, 110, 0.24), Note(880.0, 190, 0.25)))
    }

    fun playShuffle(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(Note(320.0, 55, 0.16), Note(430.0, 55, 0.16)))
    }

    fun playButtonTap(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(Note(480.0, 45, 0.12)))
    }

    fun playLevelComplete(enabled: Boolean) {
        if (!enabled) return
        playNotes(
            listOf(
                Note(523.25, 110, 0.24),
                Note(659.25, 110, 0.24),
                Note(783.99, 120, 0.26),
                Note(1046.5, 290, 0.28),
            )
        )
    }

    fun vibrate(durationMs: Long, enabled: Boolean) {
        if (!enabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() != true) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore devices without vibration capability
        }
    }

    private data class Note(val freqHz: Double, val durationMs: Int, val volume: Double)

    private fun playNotes(notes: List<Note>) {
        thread(start = true, isDaemon = true) {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@thread

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-3.5 * i / count)
                        val sample = sin(2.0 * PI * note.freqHz * t) * attack * decay * note.volume
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                            Short.MIN_VALUE.toInt(),
                            Short.MAX_VALUE.toInt()
                        ).toShort()
                    }
                    offset += count
                }

                val byteSize = pcm.size * 2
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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = notes.sumOf { it.durationMs.toLong() } + 80L
                Thread.sleep(sleepMs)
                track.release()
            } catch (_: Exception) {
                // Ignore transient audio playback issues
            }
        }
    }
}
