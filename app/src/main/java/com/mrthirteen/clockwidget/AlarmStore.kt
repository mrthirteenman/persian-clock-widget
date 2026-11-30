package com.mrthirteen.clockwidget

import android.content.Context

object AlarmStore {
    private const val PREFS = "alarm_prefs"

    fun saveAlarm(context: Context, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("hour", hour)
            .putInt("minute", minute)
            .putBoolean("enabled", true)
            .apply()
    }

    fun clearAlarm(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", false)
            .apply()
    }

    fun getAlarm(context: Context): Pair<Int, Int>? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.getBoolean("enabled", false)) {
            Pair(prefs.getInt("hour", 7), prefs.getInt("minute", 0))
        } else {
            null
        }
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", enabled)
            .apply()
    }
}
