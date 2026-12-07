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
            ACTION_UPDATE_CLOCK, Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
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

        /**
         * The widget shows HH:MM only, so it only needs one update per
         * minute. Chain one exact alarm at a time, aligned to the start of
         * the next minute. No foreground service, no per-second ticking,
         * no persistent notification.
         *
         * v1.1 lag fix: RTC_WAKEUP, not RTC. RTC never wakes a sleeping /
         * dozing phone, so while the phone was locked the alarm simply
         * never fired and the widget stayed hours behind. RTC_WAKEUP
         * briefly wakes the device for the update. setExactAndAllowWhileIdle
         * with the same PendingIntent (FLAG_UPDATE_CURRENT) replaces any
         * already-scheduled alarm, so calling this on every update path
         * re-chains the chain even if one alarm was blocked or lost —
         * the chain is self-healing: onUpdate, onReceive (update / boot /
         * timezone change / package replaced), onEnabled, refreshWidgets
         * and every updateWidget call all (re)schedule it.
         */
        private fun scheduleNextUpdate(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val now = System.currentTimeMillis()
            val triggerAt = now + (60_000 - now % 60_000)
            val canExact = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerAt, updatePendingIntent(context)
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerAt, updatePendingIntent(context)
                )
            }
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            val zone = ZoneStore.getZone(context)
            // v1.1: HH:MM only — no seconds on the widget.
            views.setTextViewText(R.id.widget_time, JalaliDate.timeLine12Minutes(zone))
            views.setTextViewText(R.id.widget_ampm, JalaliDate.ampm(zone))
            // Next-prayer chip: fits in the space freed by removing the
            // seconds. Offline calculation, approximate times. Uses the
            // separately selected azan city (AzanCities), not the widget
            // timezone.
            views.setTextViewText(
                R.id.widget_prayer, PrayerTimes.nextPrayerLine(context)
            )
            views.setTextViewText(R.id.widget_date, JalaliDate.todayLine(zone))
            // Occasion days: show the occasion in gold next to the date;
            // normal days: show the Instagram credit there instead.
            // (v1.0 behaviour, kept in v1.1.)
            val occasion = PersianOccasions.todayOccasion(zone)
            if (occasion != null) {
                views.setTextViewText(R.id.widget_occasion, "• $occasion")
                views.setViewVisibility(R.id.widget_occasion, View.VISIBLE)
                views.setViewVisibility(R.id.widget_credit, View.GONE)
            } else {
                views.setViewVisibility(R.id.widget_occasion, View.GONE)
                views.setTextViewText(R.id.widget_credit, "instagram.com/armin13amiri")
                views.setViewVisibility(R.id.widget_credit, View.VISIBLE)
            }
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
            // Tapping the widget opens our app; the alarm chip opens the alarm screen.
            val openApp = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val appPending = PendingIntent.getActivity(
                context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, appPending)
            val alarm = AlarmStore.getAlarm(context)
            if (alarm != null) {
                views.setTextViewText(
                    R.id.widget_alarm,
                    "⏰ ${JalaliDate.formatTime12(alarm.first, alarm.second)}"
                )
            } else {
                views.setTextViewText(R.id.widget_alarm, "⏰ آلارم")
            }
            val alarmIntent = Intent(context, AlarmActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val alarmPending = PendingIntent.getActivity(
                context, 2, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_alarm, alarmPending)
            manager.updateAppWidget(widgetId, views)
            // Self-healing: every widget draw re-chains the next-minute
            // alarm, so a single blocked/lost alarm can never stall the
            // widget until the app is opened again.
            scheduleNextUpdate(context)
        }

        fun refreshWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ClockWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
            // Restart the per-minute chain too: opening the app should revive
            // updates if they ever stopped.
            scheduleNextUpdate(context)
        }
    }
}
