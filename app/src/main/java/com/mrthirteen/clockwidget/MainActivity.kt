package com.mrthirteen.clockwidget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Refresh the widget whenever the app is opened, so after an update
        // the widget comes back up without needing a phone reboot.
        ClockWidgetProvider.refreshWidgets(this)
        findViewById<TextView>(R.id.main_date).text = JalaliDate.todayLine()
        findViewById<TextView>(R.id.main_time).text = JalaliDate.timeLine12() + " " + JalaliDate.ampm()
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
}
