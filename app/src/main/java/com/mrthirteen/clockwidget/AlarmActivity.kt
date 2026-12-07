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
import android.widget.ToggleButton
import java.util.Calendar

class AlarmActivity : Activity() {

    // Weekday order shown in the UI: Saturday first (Persian week).
    private val dayButtons = listOf(
        Calendar.SATURDAY to R.id.day_sat,
        Calendar.SUNDAY to R.id.day_sun,
        Calendar.MONDAY to R.id.day_mon,
        Calendar.TUESDAY to R.id.day_tue,
        Calendar.WEDNESDAY to R.id.day_wed,
        Calendar.THURSDAY to R.id.day_thu,
        Calendar.FRIDAY to R.id.day_fri
    )

    private val dayNames = mapOf(
        Calendar.SATURDAY to "شنبه",
        Calendar.SUNDAY to "یکشنبه",
        Calendar.MONDAY to "دوشنبه",
        Calendar.TUESDAY to "سه‌شنبه",
        Calendar.WEDNESDAY to "چهارشنبه",
        Calendar.THURSDAY to "پنجشنبه",
        Calendar.FRIDAY to "جمعه"
    )

    // All 7 weekdays — what «تمام هفته» means. Stored as all 7 days,
    // so AlarmScheduler repeats the alarm every day.
    private val allDays = dayButtons.map { (day, _) -> day }.toSet()

    // Guard: programmatic setChecked() fires the listeners too; without
    // this the «تمام هفته» listener and the day listeners would ping-pong.
    private var syncingWeek = false

    private fun selectedDays(): Set<Int> {
        return dayButtons.filter { (_, id) ->
            findViewById<ToggleButton>(id).isChecked
        }.map { (day, _) -> day }.toSet()
    }

    private fun syncAllWeekButton() {
        if (syncingWeek) return
        syncingWeek = true
        findViewById<ToggleButton>(R.id.day_all).isChecked =
            selectedDays() == allDays
        syncingWeek = false
    }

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
        val savedDays = AlarmStore.getRepeatDays(this)
        for ((day, id) in dayButtons) {
            findViewById<ToggleButton>(id).isChecked = day in savedDays
        }
        val allWeekButton = findViewById<ToggleButton>(R.id.day_all)
        allWeekButton.isChecked = savedDays == allDays
        // Tapping a single day keeps «تمام هفته» in sync: it stays
        // checked only while all 7 days are selected.
        for ((_, id) in dayButtons) {
            findViewById<ToggleButton>(id).setOnCheckedChangeListener { _, _ ->
                if (!syncingWeek) {
                    syncAllWeekButton()
                    updateStatus()
                }
            }
        }
        // «تمام هفته» on selects all 7 days at once; off clears them all.
        allWeekButton.setOnCheckedChangeListener { _, isChecked ->
            if (syncingWeek) return@setOnCheckedChangeListener
            syncingWeek = true
            for ((_, id) in dayButtons) {
                findViewById<ToggleButton>(id).isChecked = isChecked
            }
            syncingWeek = false
            updateStatus()
        }
        updateStatus()
        findViewById<Button>(R.id.alarm_set).setOnClickListener {
            val days = selectedDays()
            AlarmStore.saveAlarm(this, picker.hour, picker.minute, days)
            AlarmScheduler.schedule(this, picker.hour, picker.minute, days)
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
            val days = selectedDays()
            val repeatText = if (days.isEmpty()) {
                "فقط یک بار"
            } else if (days == allDays) {
                "تکرار: تمام هفته"
            } else {
                "تکرار: " + dayButtons.filter { (day, _) -> day in days }
                    .joinToString("، ") { (day, _) -> dayNames[day] ?: "" }
            }
            "آلارم تنظیم شد: ${JalaliDate.formatTime12(alarm.first, alarm.second)} — $repeatText"
        } else {
            "آلارمی تنظیم نشده"
        }
    }
}
