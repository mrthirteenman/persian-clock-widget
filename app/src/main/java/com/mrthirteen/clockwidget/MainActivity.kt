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
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Refresh the widget whenever the app is opened, so after an update
        // the widget comes back up without needing a phone reboot.
        ClockWidgetProvider.refreshWidgets(this)
        // v1.2: (re)schedule the next azan sound for the selected city.
        AzanScheduler.scheduleNext(this)
        refreshDisplay()
        // The per-minute widget updates and the alarm use exact alarms, so
        // without the permission Android batches them. Surface the grant
        // here so it cannot be missed.
        val permissionButton = findViewById<Button>(R.id.main_permission)
        val exactHint = findViewById<TextView>(R.id.main_exact_hint)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !AlarmScheduler.canScheduleExact(this)
        ) {
            exactHint.visibility = View.VISIBLE
            permissionButton.visibility = View.VISIBLE
            permissionButton.setOnClickListener {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            }
        } else {
            exactHint.visibility = View.GONE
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
                            this@MainActivity, alarm.first, alarm.second,
                            AlarmStore.getRepeatDays(this@MainActivity)
                        )
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        // Azan-city picker, grouped so the 183 cities are not one long
        // list: first «استان / منطقه» (31 provinces + «شهرهای جهان»),
        // then «شهر» with only that group's cities. The prayer chip
        // shows the selected city's times, independent of the widget
        // timezone. Default: Tehran.
        val groups = AzanCities.GROUPS
        val provinceSpinner = findViewById<Spinner>(R.id.main_azan_province)
        val azanSpinner = findViewById<Spinner>(R.id.main_azan_city)
        var restoringAzan = true
        fun setCityAdapter(cities: List<AzanCity>) {
            azanSpinner.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                cities.map { it.name }
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        }
        provinceSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            groups.map { it.first }
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        provinceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                if (restoringAzan) return
                val cities = groups[position].second
                setCityAdapter(cities)
                // The new group's first city (its capital) becomes the
                // azan city; the city listener below would not fire if
                // the city position stays 0, so save it here directly.
                val first = cities[0].name
                if (first != AzanCities.getAzanCityName(this@MainActivity)) {
                    AzanCities.setAzanCity(this@MainActivity, first)
                    ClockWidgetProvider.refreshWidgets(this@MainActivity)
                    AzanScheduler.scheduleNext(this@MainActivity)
                }
                azanSpinner.setSelection(0)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        azanSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                if (restoringAzan) return
                val selected = groups[provinceSpinner.selectedItemPosition].second[position].name
                if (selected != AzanCities.getAzanCityName(this@MainActivity)) {
                    AzanCities.setAzanCity(this@MainActivity, selected)
                    ClockWidgetProvider.refreshWidgets(this@MainActivity)
                    AzanScheduler.scheduleNext(this@MainActivity)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        // Restore the saved city: province derived from it, then the city.
        val savedAzan = AzanCities.getAzanCityName(this)
        val savedGroup = groups.indexOfFirst { (_, cities) ->
            cities.any { it.name == savedAzan }
        }.coerceAtLeast(0)
        val savedCity = groups[savedGroup].second
            .indexOfFirst { it.name == savedAzan }.coerceAtLeast(0)
        setCityAdapter(groups[savedGroup].second)
        provinceSpinner.setSelection(savedGroup)
        azanSpinner.setSelection(savedCity)
        restoringAzan = false
        // v1.2: azan sound switch (default ON). Off cancels the scheduled
        // azan alarm; on re-schedules it for the next prayer.
        val azanSoundSwitch = findViewById<Switch>(R.id.main_azan_sound)
        azanSoundSwitch.isChecked = AzanScheduler.isEnabled(this)
        azanSoundSwitch.setOnCheckedChangeListener { _, checked ->
            AzanScheduler.setEnabled(this, checked)
            AzanScheduler.scheduleNext(this)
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
