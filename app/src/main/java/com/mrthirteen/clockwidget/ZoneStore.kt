package com.mrthirteen.clockwidget

import android.content.Context
import java.util.TimeZone

/**
 * The timezone the widget displays. Stored as an IANA zone id;
 * an empty id means "the phone's own timezone".
 */
object ZoneStore {
    private const val PREFS = "clock_widget_prefs"
    private const val KEY_ZONE_ID = "zone_id"

    fun getZoneId(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ZONE_ID, "") ?: ""

    fun setZoneId(context: Context, zoneId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ZONE_ID, zoneId).apply()
    }

    fun getZone(context: Context): TimeZone {
        val id = getZoneId(context)
        return if (id.isEmpty()) TimeZone.getDefault() else TimeZone.getTimeZone(id)
    }

    /** Curated (Persian label, IANA id) list for the picker. */
    val ZONES: List<Pair<String, String>> = listOf(
        "📱 ساعت گوشی" to "",
        "تهران" to "Asia/Tehran",
        "لندن" to "Europe/London",
        "پاریس" to "Europe/Paris",
        "برلین" to "Europe/Berlin",
        "استانبول" to "Europe/Istanbul",
        "مسکو" to "Europe/Moscow",
        "دبی" to "Asia/Dubai",
        "دوحه" to "Asia/Qatar",
        "ریاض" to "Asia/Riyadh",
        "بغداد" to "Asia/Baghdad",
        "کابل" to "Asia/Kabul",
        "کراچی" to "Asia/Karachi",
        "دهلی" to "Asia/Kolkata",
        "بانکوک" to "Asia/Bangkok",
        "سنگاپور" to "Asia/Singapore",
        "پکن" to "Asia/Shanghai",
        "سئول" to "Asia/Seoul",
        "توکیو" to "Asia/Tokyo",
        "سیدنی" to "Australia/Sydney",
        "قاهره" to "Africa/Cairo",
        "لاگوس" to "Africa/Lagos",
        "تورنتو" to "America/Toronto",
        "نیویورک" to "America/New_York",
        "شیکاگو" to "America/Chicago",
        "مکزیکوسیتی" to "America/Mexico_City",
        "لس‌آنجلس" to "America/Los_Angeles",
        "سائوپائولو" to "America/Sao_Paulo"
    )
}
