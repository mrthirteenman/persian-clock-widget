package com.mrthirteen.clockwidget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Refresh the widget whenever the app is opened, so after an update
        // the widget comes back up without needing a phone reboot.
        ClockWidgetProvider.refreshWidgets(this)
        refreshDisplay()
        // Without the exact-alarm permission Android batches the per-second
        // alarms, so the seconds jump instead of ticking. Surface the grant
        // here so it cannot be missed.
        val permissionButton = findViewById<Button>(R.id.main_permission)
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
        // Timezone picker: the widget shows the selected zone's time.
        val zoneSpinner = findViewById<Spinner>(R.id.main_zone)
        zoneSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ZoneStore.ZONES.map { it.first }
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        val currentId = ZoneStore.getZoneId(this)
        zoneSpinner.setSelection(
            ZoneStore.ZONES.indexOfFirst { it.second == currentId }.coerceAtLeast(0)
        )
        zoneSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                val selected = ZoneStore.ZONES[position].second
                if (selected != ZoneStore.getZoneId(this@MainActivity)) {
                    ZoneStore.setZoneId(this@MainActivity, selected)
                    refreshDisplay()
                    ClockWidgetProvider.refreshWidgets(this@MainActivity)
                    // The stored alarm wall time now means the new zone's
                    // time, so re-schedule it for the new zone.
                    AlarmStore.getAlarm(this@MainActivity)?.let { alarm ->
                        AlarmScheduler.schedule(
                            this@MainActivity, alarm.first, alarm.second
                        )
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        findViewById<TextView>(R.id.main_credit).setOnClickListener {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/armin13amiri"))
            )
        }
        findViewById<Button>(R.id.main_alarm).setOnClickListener {
            startActivity(Intent(this, AlarmActivity::class.java))
        }
        findViewById<Button>(R.id.main_close).setOnClickListener { finish() }
    }

    private fun refreshDisplay() {
        val zone = ZoneStore.getZone(this)
        findViewById<TextView>(R.id.main_date).text = JalaliDate.todayLine(zone)
        findViewById<TextView>(R.id.main_time).text =
            JalaliDate.timeLine12(zone) + " " + JalaliDate.ampm(zone)
    }
}
