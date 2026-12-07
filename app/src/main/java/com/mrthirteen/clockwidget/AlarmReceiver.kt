package com.mrthirteen.clockwidget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            AlarmScheduler.ACTION_ALARM_FIRE -> {
                val repeatDays = AlarmStore.getRepeatDays(context)
                if (repeatDays.isNotEmpty()) {
                    // Repeating alarm: stay enabled and schedule the next
                    // occurrence on one of the selected days.
                    val alarm = AlarmStore.getAlarm(context)
                    if (alarm != null) {
                        AlarmScheduler.schedule(
                            context, alarm.first, alarm.second, repeatDays
                        )
                    }
                } else {
                    AlarmStore.setEnabled(context, false)
                }
                showAlarmNotification(context)
                ClockWidgetProvider.refreshWidgets(context)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                val alarm = AlarmStore.getAlarm(context)
                if (alarm != null) {
                    AlarmScheduler.schedule(
                        context, alarm.first, alarm.second,
                        AlarmStore.getRepeatDays(context)
                    )
                }
                AzanScheduler.scheduleNext(context)
                ClockWidgetProvider.refreshWidgets(context)
            }
        }
    }

    private fun showAlarmNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID, "آلارم", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "زنگ آلارم"
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 500, 500)
        }
        nm.createNotificationChannel(channel)
        val ringIntent = Intent(context, AlarmRingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val fullScreen = PendingIntent.getActivity(
            context, 0, ringIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_clock)
            .setContentTitle("⏰ آلارم")
            .setContentText("وقتشه بیدار شی!")
            .setPriority(Notification.PRIORITY_HIGH)
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreen, true)
            .setAutoCancel(true)
            .build()
        nm.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "alarm_channel"
        const val NOTIFICATION_ID = 1001
    }
}
