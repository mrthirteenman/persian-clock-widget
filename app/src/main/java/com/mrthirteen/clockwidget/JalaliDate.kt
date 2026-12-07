package com.mrthirteen.clockwidget

import java.util.Calendar
import java.util.TimeZone

object JalaliDate {

    private val MONTHS = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val WEEKDAYS = arrayOf(
        "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه"
    )

    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(text: String): String {
        val sb = StringBuilder()
        for (c in text) {
            sb.append(if (c in '0'..'9') PERSIAN_DIGITS[c - '0'] else c)
        }
        return sb.toString()
    }

    /** Gregorian -> Jalali (year, month 1..12, day). */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gDm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gDm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    /** Full Persian date line for today in the given zone, e.g. «دوشنبه، ۹ آذر ۱۴۰۵». */
    fun todayLine(zone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(zone)
        val (jy, jm, jd) = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val weekday = WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]
        return "$weekday، ${toPersianDigits(jd.toString())} ${MONTHS[jm - 1]} ${toPersianDigits(jy.toString())}"
    }

    /** Current time as 12-hour HH:MM:SS with Persian digits, e.g. «۰۹:۳۸:۲۵». */
    fun timeLine12(zone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(zone)
        var h = cal.get(Calendar.HOUR_OF_DAY) % 12
        if (h == 0) h = 12
        val hh = h.toString().padStart(2, '0')
        val mm = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        val ss = cal.get(Calendar.SECOND).toString().padStart(2, '0')
        return toPersianDigits("$hh:$mm:$ss")
    }

    /** Current time as 12-hour HH:MM with Persian digits, e.g. «۰۹:۳۸».
     *  Used by the widget (v1.1: no seconds on the widget, so no
     *  foreground service and no persistent notification). */
    fun timeLine12Minutes(zone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(zone)
        var h = cal.get(Calendar.HOUR_OF_DAY) % 12
        if (h == 0) h = 12
        val hh = h.toString().padStart(2, '0')
        val mm = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        return toPersianDigits("$hh:$mm")
    }

    /** Format a 24-hour time as 12-hour Persian, e.g. «۰۷:۰۰ صبح». */
    fun formatTime12(hour: Int, minute: Int): String {
        var h = hour % 12
        if (h == 0) h = 12
        val label = if (hour < 12) "صبح" else "عصر"
        return toPersianDigits("%02d:%02d".format(h, minute)) + " $label"
    }

    /** Format a 24-hour time as 24-hour HH:MM with Persian digits,
     *  e.g. «۱۴:۳۳». No AM/PM suffix — used by the prayer chip (v1.2),
     *  where a 12-hour time without its صبح/عصر label would be ambiguous
     *  (e.g. عصر at 14:33 would read ۰۲:۳۳). */
    fun formatTime24(hour: Int, minute: Int): String {
        return toPersianDigits("%02d:%02d".format(hour % 24, minute))
    }

    /** «صبح» before noon, «عصر» after noon. */
    fun ampm(zone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(zone)
        return if (cal.get(Calendar.HOUR_OF_DAY) < 12) "صبح" else "عصر"
    }
}
