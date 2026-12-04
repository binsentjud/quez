package com.example.quez

import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager

object QuizFeedback {

    fun vibrate(context: Context, isCorrect: Boolean) {

        if (!GameplaySettings.isVibrationEnabled(context)) {
            return
        }

        val vibratorManager =
            context.getSystemService(VibratorManager::class.java)
                ?: return

        val vibrator = vibratorManager.defaultVibrator

        if (!vibrator.hasVibrator()) {
            return
        }

        val effect = if (isCorrect) {

            // One continuous 300ms vibration
            VibrationEffect.createOneShot(
                300L,
                VibrationEffect.DEFAULT_AMPLITUDE
            )

        } else {

            // Vibrate, pause, vibrate
            VibrationEffect.createWaveform(
                longArrayOf(0, 100, 100, 100),
                -1
            )
        }

        vibrator.cancel()
        vibrator.vibrate(effect)
    }
}