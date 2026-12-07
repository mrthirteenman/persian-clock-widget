package com.mrthirteen.clockwidget

import android.content.Context
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Next-prayer chip for the widget — OFFLINE solar calculation, no network
 * and no location permission.
 *
 * The city comes from the separate azan-city picker in the app
 * (AzanCities — «شهر اذان» in MainActivity), NOT from the widget
 * timezone: the widget may show London time while the prayer chip shows
 * Tehran times, or vice versa. Default azan city is Tehran. All 157
 * Iranian cities (31 capitals + major cities) plus 26 world cities are
 * in AzanCities.kt with their coordinates.
 *
 * Method: MWL-style — Fajr 18°, Isha 17°, Asr Shafi'i (shadow factor 1),
 * sunrise/sunset at -0.833°. Times are APPROXIMATE (± a few minutes): they
 * come from an astronomical formula, not an official prayer timetable, and
 * lunar dates in the app can also differ by a day from the official
 * announcement.
 */
object PrayerTimes {

    private fun deg(rad: Double) = rad * 180.0 / PI
    private fun rad(deg: Double) = deg * PI / 180.0

    private fun fixAngle(a: Double): Double {
        var x = a % 360.0
        if (x < 0) x += 360.0
        return x
    }

    private fun fixHour(h: Double): Double {
        var x = h % 24.0
        if (x < 0) x += 24.0
        return x
    }

    /** Julian Day Number for 0h UT on the given Gregorian date. */
    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** Sun declination (deg) and equation of time (hours) for a Julian day. */
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))
        val ra = deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        return Pair(decl, eqTime)
    }

    /** Hour angle (deg) for the sun at [altitude] degrees, or null if the sun
     *  never reaches that altitude on this date at this latitude. */
    private fun hourAngle(lat: Double, decl: Double, altitude: Double): Double? {
        val cosH = (sin(rad(altitude)) - sin(rad(lat)) * sin(rad(decl))) /
            (cos(rad(lat)) * cos(rad(decl)))
        if (cosH < -1.0 || cosH > 1.0) return null
        return deg(acos(cosH))
    }

    /** Prayer times for one Gregorian date in [zone], as (name, hour-24h double). */
    private fun timesForDate(
        year: Int, month: Int, day: Int, lat: Double, lon: Double, zone: TimeZone
    ): List<Pair<String, Double>> {
        val probe = Calendar.getInstance(zone).apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzHours = zone.getOffset(probe.timeInMillis) / 3_600_000.0
        val (decl, eqTime) = sunPosition(julianDay(year, month, day))
        // Solar noon in local time: 12 - EqT - lon/15 + tz offset.
        val noon = fixHour(12.0 - eqTime - lon / 15.0 + tzHours)

        val sunriseH = hourAngle(lat, decl, -0.833)
        val sunsetH = sunriseH // symmetric around noon
        val sunrise = if (sunriseH != null) fixHour(noon - sunriseH / 15.0) else null
        val sunset = if (sunsetH != null) fixHour(noon + sunsetH / 15.0) else null

        // Asr (Shafi'i, shadow factor 1): sun altitude = arccot(1 + tan|lat-decl|).
        val asrAlt = deg(atan2(1.0, 1.0 + tan(rad(kotlin.math.abs(lat - decl)))))
        val asrH = hourAngle(lat, decl, asrAlt)
        val asr = if (asrH != null) fixHour(noon + asrH / 15.0) else null

        val fajrH = hourAngle(lat, decl, -18.0)
        val ishaH = hourAngle(lat, decl, -17.0)
        // High-latitude fallback: when true dawn / night never comes (e.g.
        // London in June), use sunrise - 90 min / sunset + 90 min.
        val fajr = if (fajrH != null) fixHour(noon - fajrH / 15.0)
            else sunrise?.let { fixHour(it - 1.5) }
        val isha = if (ishaH != null) fixHour(noon + ishaH / 15.0)
            else sunset?.let { fixHour(it + 1.5) }

        val out = ArrayList<Pair<String, Double>>()
        // v1.2: Fajr is shown as «صبح» (اذان صبح), and طلوع (sunrise) is
        // not an azan, so it is not listed — the chip shows the next
        // actual azan only.
        fajr?.let { out.add(Pair("صبح", it)) }
        out.add(Pair("ظهر", noon))
        asr?.let { out.add(Pair("عصر", it)) }
        sunset?.let { out.add(Pair("مغرب", it)) }
        isha?.let { out.add(Pair("عشا", it)) }
        return out.sortedBy { it.second }
    }

    /** (name, hour, minute) of the next prayer after now, for the selected azan city. */
    fun nextPrayer(context: Context): Triple<String, Int, Int> {
        val city = AzanCities.getAzanCity(context)
        val zone = TimeZone.getTimeZone(city.zoneId)
        val (lat, lon) = Pair(city.lat, city.lon)
        val now = Calendar.getInstance(zone)
        val y = now.get(Calendar.YEAR)
        val m = now.get(Calendar.MONTH) + 1
        val d = now.get(Calendar.DAY_OF_MONTH)
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        for ((name, h) in timesForDate(y, m, d, lat, lon, zone)) {
            val hour = floor(h).toInt()
            var minute = ((h - hour) * 60.0 + 0.5).toInt()
            var hh = hour
            if (minute >= 60) {
                minute -= 60
                hh += 1
            }
            if (hh * 60 + minute > nowMinutes) return Triple(name, hh % 24, minute)
        }
        // All of today's prayers have passed: tomorrow's Fajr.
        val tomorrow = Calendar.getInstance(zone).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val ty = tomorrow.get(Calendar.YEAR)
        val tm = tomorrow.get(Calendar.MONTH) + 1
        val td = tomorrow.get(Calendar.DAY_OF_MONTH)
        val fajr = timesForDate(ty, tm, td, lat, lon, zone).firstOrNull { it.first == "صبح" }
        if (fajr != null) {
            val hour = floor(fajr.second).toInt()
            var minute = ((fajr.second - hour) * 60.0 + 0.5).toInt()
            var hh = hour
            if (minute >= 60) {
                minute -= 60
                hh += 1
            }
            return Triple("صبح", hh % 24, minute)
        }
        return Triple("ظهر", 12, 0)
    }

    /**
     * (name, epoch millis) of the next azan (today if one is still ahead,
     * otherwise tomorrow's صبح), for the selected azan city.
     * Used by AzanScheduler: the name travels in the alarm intent so the
     * notification names the prayer that just fired — at the exact
     * trigger minute, nextPrayer() would already return the FOLLOWING
     * prayer, so the name must come from here, not from a fresh lookup.
     */
    fun nextPrayerWithTrigger(context: Context): Pair<String, Long> {
        val city = AzanCities.getAzanCity(context)
        val zone = TimeZone.getTimeZone(city.zoneId)
        val (lat, lon) = Pair(city.lat, city.lon)
        val now = Calendar.getInstance(zone)
        val y = now.get(Calendar.YEAR)
        val m = now.get(Calendar.MONTH) + 1
        val d = now.get(Calendar.DAY_OF_MONTH)
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        for ((name, h) in timesForDate(y, m, d, lat, lon, zone)) {
            val hour = floor(h).toInt()
            var minute = ((h - hour) * 60.0 + 0.5).toInt()
            var hh = hour
            if (minute >= 60) {
                minute -= 60
                hh += 1
            }
            if (hh * 60 + minute > nowMinutes) {
                val trigger = Calendar.getInstance(zone).apply {
                    set(Calendar.HOUR_OF_DAY, hh % 24)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                return Pair(name, trigger)
            }
        }
        // Tomorrow's صبح.
        val tomorrow = Calendar.getInstance(zone).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val ty = tomorrow.get(Calendar.YEAR)
        val tm = tomorrow.get(Calendar.MONTH) + 1
        val td = tomorrow.get(Calendar.DAY_OF_MONTH)
        val fajr = timesForDate(ty, tm, td, lat, lon, zone).firstOrNull { it.first == "صبح" }
        val (fh, fm) = if (fajr != null) {
            val hour = floor(fajr.second).toInt()
            var minute = ((fajr.second - hour) * 60.0 + 0.5).toInt()
            var hh = hour
            if (minute >= 60) {
                minute -= 60
                hh += 1
            }
            Pair(hh % 24, minute)
        } else {
            Pair(5, 30)
        }
        val trigger = tomorrow.apply {
            set(Calendar.HOUR_OF_DAY, fh)
            set(Calendar.MINUTE, fm)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return Pair("صبح", trigger)
    }

    /** Chip text, e.g. «🕌 اذان ظهر ۱۱:۵۶» (24-hour, Persian digits).
     *  v1.2: 24-hour with NO صبح/عصر suffix — the old 12-hour label
     *  collided with the prayer names صبح/عصر, and 12-hour without
     *  the label would be ambiguous (عصر at 14:33 would read ۰۲:۳۳). */
    fun nextPrayerLine(context: Context): String {
        val (name, hour, minute) = nextPrayer(context)
        return "🕌 اذان $name ${JalaliDate.formatTime24(hour, minute)}"
    }
}
