package com.example.quez

import android.content.Context

object GameplaySettings {

    private const val PREFS_NAME = "gameplay_settings"
    private const val VIBRATION = "vibration_enabled"
    private const val COLOR_PULSE = "color_pulse_enabled"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    fun isVibrationEnabled(context: Context): Boolean {
        return preferences(context)
            .getBoolean(VIBRATION, true)
    }

    fun setVibrationEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit()
            .putBoolean(VIBRATION, enabled)
            .apply()
    }

    fun isColorPulseEnabled(context: Context): Boolean {
        return preferences(context)
            .getBoolean(COLOR_PULSE, true)
    }

    fun setColorPulseEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit()
            .putBoolean(COLOR_PULSE, enabled)
            .apply()
    }
}