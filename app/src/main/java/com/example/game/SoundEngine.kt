package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var bgmJob: Job? = null
    private var bgmStep = 0

    @Volatile
    var muted: Boolean = false

    @Volatile
    private var isPlayingScreen: Boolean = false

    @Volatile
    private var isShopOpen: Boolean = false

    fun updatePlaybackContext(playing: Boolean, shopOpen: Boolean) {
        isPlayingScreen = playing
        isShopOpen = shopOpen
    }

    fun startBgm() {
        if (bgmJob?.isActive == true) return
        val notes = floatArrayOf(329.63f, 392.00f, 493.88f, 392.00f, 293.66f, 369.99f, 440.00f, 369.99f)
        bgmJob = scope.launch {
            while (isActive) {
                if (!muted && isPlayingScreen && !isShopOpen) {
                    val freq = notes[bgmStep % notes.size]
                    bgmStep++
                    playToneInternal(freq, freq, 0.30f, WaveType.SINE, 0.045f)
                }
                delay(390L)
            }
        }
    }

    fun stopBgm() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun playJump() = playToneAsync(220f, 520f, 0.16f, WaveType.SINE, 0.14f)

    fun playCoin() {
        playToneAsync(987.77f, 987.77f, 0.11f, WaveType.TRIANGLE, 0.14f, 0L)
        playToneAsync(1318.51f, 1318.51f, 0.16f, WaveType.TRIANGLE, 0.14f, 65L)
    }

    fun playMagic() = playToneAsync(760f, 240f, 0.20f, WaveType.SAWTOOTH, 0.10f)

    fun playEnemyHit() = playToneAsync(320f, 680f, 0.18f, WaveType.SQUARE, 0.11f)

    fun playHurt() = playToneAsync(210f, 75f, 0.28f, WaveType.SAWTOOTH, 0.14f)

    fun playCheckpoint() {
        val freqs = floatArrayOf(440f, 554.37f, 659.25f, 880f)
        freqs.forEachIndexed { idx, f ->
            playToneAsync(f, f * 1.02f, 0.18f, WaveType.TRIANGLE, 0.12f, idx * 60L)
        }
    }

    fun playLevelUp() {
        val freqs = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f, 1318.5f)
        freqs.forEachIndexed { idx, f ->
            playToneAsync(f, f, 0.24f, WaveType.TRIANGLE, 0.13f, idx * 80L)
        }
    }

    fun playShopBuy() {
        val freqs = floatArrayOf(587.33f, 880f, 1174.66f)
        freqs.forEachIndexed { idx, f ->
            playToneAsync(f, f, 0.16f, WaveType.SINE, 0.12f, idx * 55L)
        }
    }

    fun playShopError() = playToneAsync(150f, 110f, 0.15f, WaveType.SAWTOOTH, 0.10f)

    fun playPlantRustle() = playToneAsync(440f, 620f, 0.08f, WaveType.TRIANGLE, 0.05f)

    fun playMenuBtnPress(isGold: Boolean) {
        if (isGold) {
            playToneAsync(523.25f, 783.99f, 0.13f, WaveType.TRIANGLE, 0.11f)
        } else {
            playToneAsync(392.0f, 587.33f, 0.13f, WaveType.SINE, 0.11f)
        }
    }

    fun release() {
        stopBgm()
        scope.cancel()
    }

    private enum class WaveType { SINE, TRIANGLE, SAWTOOTH, SQUARE }

    private fun playToneAsync(
        freqStart: Float,
        freqEnd: Float,
        durationSec: Float,
        wave: WaveType,
        gain: Float,
        delayMs: Long = 0L
    ) {
        if (muted) return
        scope.launch {
            if (delayMs > 0L) delay(delayMs)
            if (!muted) {
                playToneInternal(freqStart, freqEnd, durationSec, wave, gain)
            }
        }
    }

    private fun playToneInternal(
        freqStart: Float,
        freqEnd: Float,
        durationSec: Float,
        wave: WaveType,
        gainPeak: Float
    ) {
        val sampleRate = 22050
        val count = max(1, (sampleRate * durationSec).toInt())
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count.toFloat()
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += (2.0 * PI * freq) / sampleRate
            val normalized = when (wave) {
                WaveType.SINE -> sin(phase)
                WaveType.TRIANGLE -> {
                    val p = (phase / (2.0 * PI)) % 1.0
                    4.0 * kotlin.math.abs(p - 0.5) - 1.0
                }
                WaveType.SAWTOOTH -> {
                    val p = (phase / (2.0 * PI)) % 1.0
                    2.0 * p - 1.0
                }
                WaveType.SQUARE -> if (sin(phase) >= 0.0) 1.0 else -1.0
            }
            val env = exp((-4.5 * t).toDouble())
            val sample = (normalized * gainPeak * env * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = sample.toShort()
        }

        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val byteSize = max(minBuf, buffer.size * 2)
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

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((durationSec * 1000).toLong() + 20L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe fallback if audio hardware is unavailable in headless test/container
        }
    }
}
