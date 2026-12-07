package com.mrthirteen.clockwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Azan sound scheduling (v1.2).
 *
 * At each next prayer time (PrayerTimes, for the selected azan city)
 * an exact alarm fires AzanReceiver, which plays the short bundled
 * azan sound (res/raw/azan_short.mp3, 7 seconds — NOT a full clip)
 * via a notification, then schedules the following prayer.
 * No network, no streaming: the sound file is bundled in the app.
 */
object AzanScheduler {
    const val ACTION_AZAN_FIRE = "com.mrthirteen.clockwidget.AZAN_FIRE"
    const val EXTRA_PRAYER_NAME = "prayer_name"
    private const val REQUEST_CODE = 1002
    private const val PREFS = "azan_sound_prefs"
    private const val KEY_ENABLED = "enabled"

    /** Azan sound on/off. Default ON. */
    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, enabled).apply()
    }

    /** Schedule the next azan sound (or cancel it when disabled). */
    fun scheduleNext(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!isEnabled(context)) {
            am.cancel(azanPendingIntent(context))
            return
        }
        val (name, trigger) = PrayerTimes.nextPrayerWithTrigger(context)
        val pi = azanPendingIntent(context, name)
        if (AlarmScheduler.canScheduleExact(context)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
        }
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(azanPendingIntent(context))
    }

    private fun azanPendingIntent(context: Context, prayerName: String? = null): PendingIntent {
        val intent = Intent(context, AzanReceiver::class.java).apply {
            action = ACTION_AZAN_FIRE
            if (prayerName != null) putExtra(EXTRA_PRAYER_NAME, prayerName)
        }
        return PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
