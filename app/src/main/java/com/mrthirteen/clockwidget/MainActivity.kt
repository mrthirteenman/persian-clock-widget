package com.mrthirteen.clockwidget

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<TextView>(R.id.main_date).text = JalaliDate.todayLine()
        findViewById<TextView>(R.id.main_time).text = JalaliDate.timeLine()
        findViewById<Button>(R.id.main_close).setOnClickListener { finish() }
    }
}
