package com.elysium369.payasaarco.core.media

import android.media.audiofx.*
import android.util.Log

class PayasaAudioEngine(private val audioSessionId: Int) {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    init {
        try {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = true }
            virtualizer = Virtualizer(0, audioSessionId).apply { enabled = true }
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply { enabled = true }
        } catch (e: Exception) {
            Log.e("PayasaAudioEngine", "Error initializing audio effects", e)
        }
    }

    fun setBassBoost(strength: Short) {
        bassBoost?.setStrength(strength)
    }

    fun setVirtualizer(strength: Short) {
        virtualizer?.setStrength(strength)
    }

    fun setBandLevel(band: Short, level: Short) {
        equalizer?.setBandLevel(band, level)
    }

    fun getBandCount(): Short = equalizer?.numberOfBands ?: 0

    fun getBandCenterFreq(band: Short): Int = equalizer?.getCenterFreq(band) ?: 0

    fun release() {
        equalizer?.release()
        bassBoost?.release()
        virtualizer?.release()
        loudnessEnhancer?.release()
    }

    companion object {
        val PRESETS = listOf(
            "Payasa Flat",
            "Payasa Bass",
            "Payasa Club",
            "Payasa Rock",
            "Payasa Pop",
            "Payasa Jazz",
            "Payasa Vocal",
            "Payasa Madrugada"
        )
    }
}
