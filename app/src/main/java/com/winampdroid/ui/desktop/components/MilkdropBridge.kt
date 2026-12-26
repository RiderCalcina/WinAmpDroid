package com.winampdroid.ui.desktop.components

import android.util.Base64
import android.webkit.JavascriptInterface

/**
 * Thread-safe Bridge between Android Native Audio and Chromium WebGL2 MilkDrop 2 (Butterchurn).
 *
 * Eliminates high-frequency evaluateJavascript() IPC calls that saturate
 * the Android Main Looper and freeze UI controls after playing several songs.
 * WebGL pulls real PCM waveform + audio energy directly on requestAnimationFrame.
 */
class MilkdropBridge {
    @Volatile private var bass: Float = 0f
    @Volatile private var mid: Float = 0f
    @Volatile private var treble: Float = 0f
    @Volatile private var pcmBase64: String = ""
    @Volatile private var isPlaying: Boolean = false
    @Volatile private var isPaused: Boolean = false

    // Preallocated 1024-byte buffer mapped to 0..255 (centered at 128) for Butterchurn WebGL2
    private val pcmByteBuffer = ByteArray(1024) { 128.toByte() }
    private val pcmLock = Any()

    @JavascriptInterface
    fun getBass(): Float = bass

    @JavascriptInterface
    fun getMid(): Float = mid

    @JavascriptInterface
    fun getTreble(): Float = treble

    @JavascriptInterface
    fun getPcmBase64(): String = pcmBase64

    @JavascriptInterface
    fun getPlaybackState(): Int = when {
        !isPlaying && !isPaused -> 0
        isPaused -> 2
        else -> 1
    }

    fun updateAudio(b: Float, m: Float, t: Float) {
        bass = b
        mid = m
        treble = t
    }

    fun updatePcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        synchronized(pcmLock) {
            val len = minOf(samples.size, pcmByteBuffer.size)
            for (i in 0 until len) {
                val mapped = (samples[i].toInt() shr 8) + 128
                pcmByteBuffer[i] = mapped.coerceIn(0, 255).toByte()
            }
            for (i in len until pcmByteBuffer.size) {
                pcmByteBuffer[i] = 128.toByte()
            }
            pcmBase64 = Base64.encodeToString(pcmByteBuffer, Base64.NO_WRAP)
        }
    }

    fun updateState(playing: Boolean, paused: Boolean) {
        isPlaying = playing
        isPaused = paused
        if (!playing && !paused) {
            pcmBase64 = ""
        }
    }
}

