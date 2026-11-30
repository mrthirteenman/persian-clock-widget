package com.mrthirteen.clockwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.view.View
import android.widget.RemoteViews

class ClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
        scheduleNextUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_UPDATE_CLOCK, Intent.ACTION_BOOT_COMPLETED -> {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, ClockWidgetProvider::class.java)
                )
                for (id in ids) {
                    updateWidget(context, manager, id)
                }
                scheduleNextUpdate(context)
            }
        }
    }

    override fun onEnabled(context: Context) {
        scheduleNextUpdate(context)
    }

    override fun onDisabled(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(updatePendingIntent(context))
    }

    companion object {
        const val ACTION_UPDATE_CLOCK = "com.mrthirteen.clockwidget.UPDATE_CLOCK"

        private fun updatePendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, ClockWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_CLOCK
            }
            return PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun scheduleNextUpdate(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            // Chain one exact alarm at a time: setRepeating() is inexact on
            // Android 12+ and gets batched, so the seconds would not tick.
            val triggerAt = System.currentTimeMillis() + 1_000
            val canExact = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC, triggerAt, updatePendingIntent(context)
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC, triggerAt, updatePendingIntent(context)
                )
            }
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setTextViewText(R.id.widget_time, JalaliDate.timeLine12())
            views.setTextViewText(R.id.widget_ampm, JalaliDate.ampm())
            views.setTextViewText(R.id.widget_date, JalaliDate.todayLine())
            views.setTextViewText(R.id.widget_credit, "instagram.com/armin13amiri")
            val openClock = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val pending = PendingIntent.getActivity(
                context, 0, openClock,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            val openInstagram = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://instagram.com/armin13amiri")
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val instagramPending = PendingIntent.getActivity(
                context, 1, openInstagram,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_credit, instagramPending)
            val alarm = AlarmStore.getAlarm(context)
            if (alarm != null) {
                views.setTextViewText(
                    R.id.widget_alarm,
                    "⏰ ${JalaliDate.formatTime12(alarm.first, alarm.second)}"
                )
            } else {
                views.setTextViewText(R.id.widget_alarm, "⏰ تنظیم آلارم")
            }
            val alarmIntent = Intent(context, AlarmActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val alarmPending = PendingIntent.getActivity(
                context, 2, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_alarm_row, alarmPending)
            views.setOnClickPendingIntent(R.id.widget_alarm, alarmPending)
            val occasion = PersianOccasions.todayOccasion()
            if (occasion != null) {
                views.setTextViewText(R.id.widget_occasion, occasion)
                views.setViewVisibility(R.id.widget_occasion, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_occasion, View.GONE)
            }
            manager.updateAppWidget(widgetId, views)
        }

        fun refreshWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ClockWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }
    }
}
