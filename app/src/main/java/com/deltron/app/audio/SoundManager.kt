package com.deltron.app.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class SoundManager {

    private val scope = CoroutineScope(Dispatchers.Default)

    /**
     * Synthesizes an electronic sci-fi glitch sweep directly into PCM and plays it.
     */
    fun playGlitchSound() {
        scope.launch {
            val sampleRate = 44100
            val durationMs = 300
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                // Frequency sweep from 80Hz up to 800Hz, then swept rapidly back to 50Hz
                val progress = i.toDouble() / numSamples
                val freq = if (progress < 0.5) {
                    80.0 + (720.0 * (progress * 2.0))
                } else {
                    800.0 - (750.0 * ((progress - 0.5) * 2.0))
                }
                
                // Base sine wave modulated by low frequency FM
                val fm = sin(2.0 * Math.PI * 15.0 * t) * 20.0
                val sine = sin(2.0 * Math.PI * (freq + fm) * t)
                
                // Add high frequency crackle noise
                val noise = if (Math.random() < 0.15) (Math.random() * 2.0 - 1.0) * 0.2 else 0.0
                
                // Envelope window fade out
                val envelope = if (progress > 0.8) (1.0 - progress) / 0.2 else 1.0
                
                buffer[i] = ((sine + noise) * envelope * Short.MAX_VALUE * 0.25).toInt().toShort()
            }

            playPcmBuffer(buffer, sampleRate)
        }
    }

    /**
     * Synthesizes a fast high-pitched haptic-like clicking feed.
     */
    fun playTapSound() {
        scope.launch {
            val sampleRate = 44100
            val durationMs = 50
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                // Rapidly exponential pitch decay from 1200Hz to 150Hz
                val freq = 150.0 + 1050.0 * Math.exp(-60.0 * t)
                val sine = sin(2.0 * Math.PI * freq * t)
                val envelope = 1.0 - progress
                buffer[i] = (sine * envelope * Short.MAX_VALUE * 0.15).toInt().toShort()
            }

            playPcmBuffer(buffer, sampleRate)
        }
    }

    /**
     * Synthesizes an elegant, arpeggiated pentatonic chord.
     */
    fun playSuccessSound() {
        scope.launch {
            val sampleRate = 44100
            // Synthesis of 4 overlapping notes: C5 (523.25Hz), E5 (659.25Hz), G5 (783.99Hz), C6 (1046.50Hz)
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            val noteDelaySamples = (sampleRate * 0.07).toInt()
            val totalDurationMs = 500
            val totalSamples = (sampleRate * (totalDurationMs / 1000.0)).toInt()
            val buffer = ShortArray(totalSamples)

            for (i in 0 until totalSamples) {
                var mixedSample = 0.0
                for (noteIdx in notes.indices) {
                    val noteStartSample = noteIdx * noteDelaySamples
                    if (i >= noteStartSample) {
                        val sampleInNote = i - noteStartSample
                        val t = sampleInNote.toDouble() / sampleRate
                        val noteProgress = sampleInNote.toDouble() / (sampleRate * 0.25)
                        if (noteProgress < 1.0) {
                            val freq = notes[noteIdx]
                            // Triangle wave approximation
                            val phase = (freq * t) % 1.0
                            val tri = if (phase < 0.5) 4.0 * phase - 1.0 else 3.0 - 4.0 * phase
                            val envelope = 1.0 - noteProgress
                            mixedSample += tri * envelope * 0.2
                        }
                    }
                }
                buffer[i] = (mixedSample * Short.MAX_VALUE * 0.3).toInt().toShort()
            }

            playPcmBuffer(buffer, sampleRate)
        }
    }

    /**
     * Synthesizes a low cyber warnings fail bass sweep.
     */
    fun playFailSound() {
        scope.launch {
            val sampleRate = 44100
            val durationMs = 350
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                // Deep pitch decay from 120Hz to 45Hz
                val freq = 120.0 - 75.0 * progress
                // Sawtooth wave synthesis
                val phase = (freq * t) % 1.0
                val saw = 2.0 * phase - 1.0
                // Low-pass filter approximation by averaging samples
                val envelope = 1.0 - progress
                buffer[i] = (saw * envelope * Short.MAX_VALUE * 0.2).toInt().toShort()
            }

            playPcmBuffer(buffer, sampleRate)
        }
    }

    /**
     * Synthesizes a quick, soft progress tick.
     */
    fun playTickSound() {
        scope.launch {
            val sampleRate = 44100
            val durationMs = 20
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val sine = sin(2.0 * Math.PI * 800.0 * t)
                val envelope = 1.0 - progress
                buffer[i] = (sine * envelope * Short.MAX_VALUE * 0.08).toInt().toShort()
            }

            playPcmBuffer(buffer, sampleRate)
        }
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            track = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufferSize.coerceAtLeast(buffer.size * 2),
                AudioTrack.MODE_STATIC
            )
            track.write(buffer, 0, buffer.size)
            track.play()
            
            // Static track requires wait time before release
            val playDurationMs = (buffer.size.toDouble() / sampleRate * 1000).toLong()
            Thread.sleep(playDurationMs + 50)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
