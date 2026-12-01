package com.example.audio

import android.content.Context
import android.os.Vibrator

class HapticManager(context: Context) {

    private val vibrator: Vibrator? = try {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    } catch (e: Exception) {
        null
    }

    fun vibrateEatNormal() {
        vibrate(20)
    }

    fun vibrateEatGolden() {
        vibrate(40)
    }
    
    fun vibrateEatRare() {
        vibrate(60)
    }

    fun vibratePowerUp() {
        vibratePattern(longArrayOf(0, 30, 50, 30))
    }

    fun vibrateLevelUp() {
        vibratePattern(longArrayOf(0, 50, 50, 50))
    }

    fun vibrateGameOver() {
        vibratePattern(longArrayOf(0, 100, 100, 250))
    }

    private fun vibrate(duration: Long) {
        if (vibrator != null && vibrator.hasVibrator()) {
            try {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun vibratePattern(pattern: LongArray) {
        if (vibrator != null && vibrator.hasVibrator()) {
            try {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
