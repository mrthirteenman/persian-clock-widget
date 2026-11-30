package com.mrthirteen.clockwidget

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.TimePicker

class AlarmActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm)
        val picker = findViewById<TimePicker>(R.id.alarm_picker)
        picker.setIs24HourView(false)
        val alarm = AlarmStore.getAlarm(this)
        if (alarm != null) {
            picker.hour = alarm.first
            picker.minute = alarm.second
        }
        updateStatus()
        findViewById<Button>(R.id.alarm_set).setOnClickListener {
            AlarmStore.saveAlarm(this, picker.hour, picker.minute)
            AlarmScheduler.schedule(this, picker.hour, picker.minute)
            ClockWidgetProvider.refreshWidgets(this)
            updateStatus()
        }
        findViewById<Button>(R.id.alarm_cancel).setOnClickListener {
            AlarmStore.clearAlarm(this)
            AlarmScheduler.cancel(this)
            ClockWidgetProvider.refreshWidgets(this)
            updateStatus()
        }
        val permissionButton = findViewById<Button>(R.id.alarm_permission)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !AlarmScheduler.canScheduleExact(this)
        ) {
            permissionButton.visibility = View.VISIBLE
            permissionButton.setOnClickListener {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            }
        } else {
            permissionButton.visibility = View.GONE
        }
        findViewById<Button>(R.id.alarm_close).setOnClickListener { finish() }
    }

    private fun updateStatus() {
        val alarm = AlarmStore.getAlarm(this)
        findViewById<TextView>(R.id.alarm_status).text = if (alarm != null) {
            "آلارم تنظیم شد: ${JalaliDate.formatTime12(alarm.first, alarm.second)}"
        } else {
            "آلارمی تنظیم نشده"
        }
    }
}
