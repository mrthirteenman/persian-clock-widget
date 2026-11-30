package com.mrthirteen.clockwidget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
