package com.mrthirteen.clockwidget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.content.ContextCompat

/**
 * Foreground service that ticks the widget every second.
 *
 * The chained AlarmManager approach is at Android's mercy: on Android 12+
 * (and MIUI in particular) the alarms get batched, so the seconds jump
 * 5-8 seconds at a time instead of ticking. This service updates the
 * widget itself on a 1-second loop, aligned to the second boundary, and
 * does not depend on alarms at all. The alarm chain is kept as a fallback
 * for the moments the service is being restarted.
 */
class ClockTickService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            ClockWidgetProvider.refreshWidgets(this@ClockTickService)
            handler.postDelayed(this, 1000 - (System.currentTimeMillis() % 1000))
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        handler.removeCallbacks(tick)
        handler.post(tick)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "ثانیه‌شمار ویجت", NotificationManager.IMPORTANCE_LOW
            ).apply { description = "به‌روزرسانی هر ثانیه‌ی ویجت ساعت" }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("ساعت سیزده")
            .setContentText("ثانیه‌شمار ویجت فعال است")
            .setSmallIcon(R.drawable.ic_clock)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "tick_channel"
        const val NOTIFICATION_ID = 1002

        /** Start the ticker, but only while at least one widget is placed. */
        fun ensureRunning(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ClockWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            ContextCompat.startForegroundService(
                context, Intent(context, ClockTickService::class.java)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ClockTickService::class.java))
        }
    }
}
