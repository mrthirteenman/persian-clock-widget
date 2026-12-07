package com.mrthirteen.clockwidget

import android.content.Context
import java.util.Calendar

object AlarmStore {
    private const val PREFS = "alarm_prefs"

    /**
     * Repeat weekdays as Calendar.DAY_OF_WEEK values (1 = Sunday .. 7 = Saturday).
     * Empty set = one-time alarm (the v1.0 behaviour).
     */
    fun saveAlarm(context: Context, hour: Int, minute: Int, repeatDays: Set<Int> = emptySet()) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("hour", hour)
            .putInt("minute", minute)
            .putBoolean("enabled", true)
            .putStringSet(
                "repeat_days",
                repeatDays.map { it.toString() }.toSet()
            )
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

    fun getRepeatDays(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet("repeat_days", emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.filter { it in Calendar.SUNDAY..Calendar.SATURDAY }
            ?.toSet() ?: emptySet()
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", enabled)
            .apply()
    }
}
