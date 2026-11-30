package com.mrthirteen.clockwidget

import java.util.Calendar
import java.util.TimeZone

/**
 * Official Iranian calendar occasions, shown on the widget when today has one.
 * Solar (Jalali) occasions are fixed dates; lunar (Hijri) occasions are computed
 * with the civil Islamic (Kuwaiti) calendar, which can occasionally differ by
 * a day from the officially announced date.
 */
object PersianOccasions {

    private data class Occasion(val name: String, val isHoliday: Boolean, val emoji: String)

    private val SOLAR: Map<Pair<Int, Int>, Occasion> = mapOf(
        Pair(1, 1) to Occasion("جشن نوروز", true, "🎉"),
        Pair(1, 2) to Occasion("عیدنوروز", true, "🎉"),
        Pair(1, 3) to Occasion("عیدنوروز", true, "🎉"),
        Pair(1, 4) to Occasion("عیدنوروز", true, "🎉"),
        Pair(1, 12) to Occasion("روز جمهوری اسلامی ایران", true, "🎉"),
        Pair(1, 13) to Occasion("روز طبیعت", true, "🌿"),
        Pair(3, 14) to Occasion("رحلت حضرت امام خمینی", true, "🏴"),
        Pair(3, 15) to Occasion("قیام ۱۵ خرداد", true, "🏴"),
        Pair(11, 22) to Occasion("پیروزی انقلاب اسلامی ایران", true, "🎉"),
        Pair(12, 29) to Occasion("روز ملی شدن صنعت نفت ایران", true, "🎉"),
        Pair(7, 1) to Occasion("آغاز سال تحصیلی", false, "📚"),
        Pair(7, 7) to Occasion("روز آتش‌نشانی و ایمنی", false, "🚒"),
        Pair(8, 13) to Occasion("روز دانش‌آموز", false, "📚"),
        Pair(9, 16) to Occasion("روز دانشجو", false, "🎓"),
        Pair(10, 19) to Occasion("قیام خونین مردم قم", false, "🏴"),
        Pair(12, 5) to Occasion("روز بزرگداشت خواجه نصیرالدین طوسی و روز مهندس", false, "⚙️"),
        Pair(12, 15) to Occasion("روز درختکاری", false, "🌳")
    )

    private val LUNAR: Map<Pair<Int, Int>, Occasion> = mapOf(
        Pair(1, 1) to Occasion("آغاز سال هجری قمری", false, "📅"),
        Pair(1, 9) to Occasion("تاسوعای حسینی", true, "🏴"),
        Pair(1, 10) to Occasion("عاشورای حسینی", true, "🏴"),
        Pair(2, 20) to Occasion("اربعین حسینی", true, "🏴"),
        Pair(2, 28) to Occasion("رحلت رسول اکرم و شهادت امام حسن مجتبی", true, "🏴"),
        Pair(3, 17) to Occasion("میلاد رسول اکرم و امام جعفر صادق", true, "🎉"),
        Pair(4, 3) to Occasion("شهادت حضرت فاطمه زهرا", true, "🏴"),
        Pair(7, 13) to Occasion("میلاد امام علی", true, "🎉"),
        Pair(7, 27) to Occasion("مبعث رسول اکرم", true, "🎉"),
        Pair(8, 15) to Occasion("میلاد حضرت مهدی", true, "🎉"),
        Pair(9, 19) to Occasion("ضربت خوردن امام علی", true, "🏴"),
        Pair(9, 21) to Occasion("شهادت امام علی", true, "🏴"),
        Pair(10, 1) to Occasion("عید سعید فطر", true, "🎉"),
        Pair(10, 25) to Occasion("شهادت امام جعفر صادق", true, "🏴"),
        Pair(12, 10) to Occasion("عید سعید قربان", true, "🎉"),
        Pair(12, 18) to Occasion("عید سعید غدیر خم", true, "🎉")
    )

    private fun gregToJdn(gy: Int, gm: Int, gd: Int): Int {
        val a = (14 - gm) / 12
        val y = gy + 4800 - a
        val m = gm + 12 * a - 3
        return gd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    /** Civil Islamic (Kuwaiti) calendar date -> Julian Day Number. */
    private fun hijriToJdn(hy: Int, hm: Int, hd: Int): Int {
        // ceil(29.5 * (hm - 1)) in integer math: (59 * (hm - 1) + 1) / 2
        return hd + (59 * (hm - 1) + 1) / 2 + (hy - 1) * 354 +
            (3 + 11 * hy) / 30 + 1948439 - 1
    }

    private fun hijriMonthLength(hy: Int, hm: Int): Int {
        return if (hm == 12) {
            hijriToJdn(hy + 1, 1, 1) - hijriToJdn(hy, 12, 1)
        } else {
            hijriToJdn(hy, hm + 1, 1) - hijriToJdn(hy, hm, 1)
        }
    }

    /** Julian Day Number -> Hijri date, found by searching candidate years. */
    private fun jdnToHijri(jdn: Int, gregYear: Int): Triple<Int, Int, Int> {
        val approx = (gregYear - 622) * 33 / 32
        for (hy in approx - 2..approx + 2) {
            val start = hijriToJdn(hy, 1, 1)
            val end = hijriToJdn(hy + 1, 1, 1)
            if (jdn in start until end) {
                var dayOfYear = jdn - start + 1
                var hm = 1
                while (true) {
                    val monthLength = hijriMonthLength(hy, hm)
                    if (dayOfYear <= monthLength) return Triple(hy, hm, dayOfYear)
                    dayOfYear -= monthLength
                    hm++
                }
            }
        }
        return Triple(0, 0, 0)
    }

    /** Today's occasion text, e.g. «🎉 جشن نوروز • تعطیل», or null when there is none. */
    fun todayOccasion(zone: TimeZone = TimeZone.getDefault()): String? {
        val cal = Calendar.getInstance(zone)
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (_, jm, jd) = JalaliDate.gregorianToJalali(gy, gm, gd)
        SOLAR[Pair(jm, jd)]?.let { return format(it) }
        val jdn = gregToJdn(gy, gm, gd)
        val (hy, hm, hd) = jdnToHijri(jdn, gy)
        LUNAR[Pair(hm, hd)]?.let { return format(it) }
        // شهادت امام رضا falls on the last day of Safar (29th or 30th).
        if (hm == 2 && hd == hijriMonthLength(hy, 2)) {
            return format(Occasion("شهادت امام رضا", true, "🏴"))
        }
        return null
    }

    private fun format(o: Occasion): String {
        return if (o.isHoliday) "${o.emoji} ${o.name} • تعطیل" else "${o.emoji} ${o.name}"
    }
}
