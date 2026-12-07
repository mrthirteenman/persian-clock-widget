package com.mrthirteen.clockwidget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri

/**
 * Fires at each prayer time (scheduled by AzanScheduler): shows an
 * «اذان <type>» notification whose channel sound is the short bundled
 * azan sound (res/raw/azan_short.mp3, 7 seconds), then schedules the
 * next prayer. Also re-schedules after boot.
 *
 * The sound plays through the notification channel (setSound with the
 * bundled raw resource), not through MediaPlayer in the receiver and
 * not through the phone's default notification sound.
 */
class AzanReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            AzanScheduler.ACTION_AZAN_FIRE -> {
                if (AzanScheduler.isEnabled(context)) {
                    // The prayer name comes from the alarm intent: at the
                    // exact trigger minute a fresh lookup would already
                    // return the FOLLOWING prayer.
                    val name = intent.getStringExtra(AzanScheduler.EXTRA_PRAYER_NAME)
                        ?: PrayerTimes.nextPrayer(context).first
                    showAzanNotification(context, name)
                }
                // Always reschedule for the following prayer, even if the
                // sound is off, so turning it back on needs no reboot.
                AzanScheduler.scheduleNext(context)
                ClockWidgetProvider.refreshWidgets(context)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                AzanScheduler.scheduleNext(context)
            }
        }
    }

    private fun showAzanNotification(context: Context, prayerName: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = Uri.parse(
            "android.resource://${context.packageName}/${R.raw.azan_short}"
        )
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        // Channel sound is fixed at channel creation; this channel is new
        // in v1.2, so it is created here with the bundled azan sound.
        val channel = NotificationChannel(
            CHANNEL_ID, "اذان", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "صدای کوتاه اذان سر وقت نماز"
            setSound(soundUri, audioAttributes)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 300, 300)
        }
        nm.createNotificationChannel(channel)
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_clock)
            .setContentTitle("🕌 اذان $prayerName")
            .setContentText("وقت نماز $prayerName است")
            .setPriority(Notification.PRIORITY_HIGH)
            .setCategory(Notification.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()
        nm.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "azan_channel"
        const val NOTIFICATION_ID = 1003
    }
}
