package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator

class RetroSoundManager {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            // MAX_VOLUME is 100
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        } catch (e: Exception) {
            // Ignore if device fails to init
        }
    }

    fun playEatNormal() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
    }

    fun playEatGolden() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 60)
    }

    fun playEatRare() {
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_INCALL_LITE, 80)
    }

    fun playPowerUp() {
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 150)
    }

    fun playLevelUp() {
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_CONFIRM, 250)
    }

    fun playGameOver() {
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 500)
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
