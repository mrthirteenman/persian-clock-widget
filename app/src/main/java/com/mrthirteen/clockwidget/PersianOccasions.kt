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
    Pair(1, 6) to Occasion("روز امید، زادروز زرتشت", false, "🌞"),
    Pair(1, 12) to Occasion("روز جمهوری اسلامی ایران", true, "🎉"),
    Pair(1, 13) to Occasion("روز طبیعت", true, "🌿"),
    Pair(1, 29) to Occasion("روز ارتش", false, "🪖"),
    Pair(2, 1) to Occasion("روز بزرگداشت سعدی", false, "📖"),
    Pair(2, 3) to Occasion("روز بزرگداشت شیخ بهایی و روز معماری", false, "🏛️"),
    Pair(2, 10) to Occasion("روز ملی خلیج فارس", false, "🌊"),
    Pair(2, 12) to Occasion("روز معلم", false, "📚"),
    Pair(2, 25) to Occasion("روز بزرگداشت فردوسی", false, "📖"),
    Pair(2, 27) to Occasion("روز ارتباطات و روابط عمومی", false, "📡"),
    Pair(2, 28) to Occasion("روز بزرگداشت حکیم عمر خیام", false, "🔭"),
    Pair(3, 1) to Occasion("روز بزرگداشت ملاصدرا و روز بهره‌وری", false, "📖"),
    Pair(3, 3) to Occasion("فتح خرمشهر", false, "🪖"),
    Pair(3, 14) to Occasion("رحلت حضرت امام خمینی", true, "🏴"),
    Pair(3, 15) to Occasion("قیام ۱۵ خرداد", true, "🏴"),
    Pair(3, 25) to Occasion("روز ملی گل و گیاه", false, "🌸"),
    Pair(4, 1) to Occasion("روز اصناف و روز تبلیغ و اطلاع‌رسانی دینی", false, "📢"),
    Pair(4, 7) to Occasion("شهادت دکتر بهشتی و روز قوه قضائیه", false, "🏴"),
    Pair(4, 10) to Occasion("روز صنعت و معدن", false, "⚙️"),
    Pair(4, 14) to Occasion("روز قلم", false, "✒️"),
    Pair(4, 25) to Occasion("روز بهزیستی و تأمین اجتماعی", false, "🤝"),
    Pair(5, 8) to Occasion("روز بزرگداشت شیخ شهاب‌الدین سهروردی", false, "📖"),
    Pair(5, 17) to Occasion("روز خبرنگار", false, "📰"),
    Pair(5, 26) to Occasion("آغاز بازگشت آزادگان", false, "🕊️"),
    Pair(6, 1) to Occasion("روز بزرگداشت ابوعلی سینا و روز پزشک", false, "⚕️"),
    Pair(6, 5) to Occasion("روز بزرگداشت محمد بن زکریای رازی و روز داروساز", false, "💊"),
    Pair(6, 8) to Occasion("شهادت رجایی و باهنر و روز مبارزه با تروریسم", false, "🏴"),
    Pair(6, 13) to Occasion("روز بزرگداشت ابوریحان بیرونی", false, "🔭"),
    Pair(6, 17) to Occasion("قیام ۱۷ شهریور", false, "🏴"),
    Pair(6, 21) to Occasion("روز سینما", false, "🎬"),
    Pair(6, 27) to Occasion("روز شعر و ادب پارسی و بزرگداشت استاد شهریار", false, "📖"),
    Pair(6, 31) to Occasion("آغاز هفته دفاع مقدس", false, "🪖"),
    Pair(7, 1) to Occasion("آغاز سال تحصیلی", false, "📚"),
    Pair(7, 7) to Occasion("روز آتش‌نشانی و ایمنی", false, "🚒"),
    Pair(7, 8) to Occasion("روز بزرگداشت مولوی", false, "📖"),
    Pair(7, 13) to Occasion("روز نیروی انتظامی", false, "👮"),
    Pair(7, 14) to Occasion("روز دامپزشکی", false, "🐾"),
    Pair(7, 16) to Occasion("روز ملی کودک", false, "🧒"),
    Pair(7, 20) to Occasion("روز بزرگداشت حافظ", false, "📖"),
    Pair(7, 26) to Occasion("روز تربیت بدنی و ورزش", false, "⚽"),
    Pair(8, 1) to Occasion("روز آمار و برنامه‌ریزی", false, "📊"),
    Pair(8, 8) to Occasion("روز نوجوان", false, "🧒"),
    Pair(8, 13) to Occasion("روز دانش‌آموز", false, "📚"),
    Pair(8, 14) to Occasion("روز فرهنگ عمومی", false, "🎭"),
    Pair(8, 24) to Occasion("روز کتاب و کتابخوانی", false, "📖"),
    Pair(9, 5) to Occasion("روز بسیج مستضعفان", false, "🪖"),
    Pair(9, 7) to Occasion("روز نیروی دریایی", false, "⚓"),
    Pair(9, 10) to Occasion("روز مجلس", false, "🏛️"),
    Pair(9, 12) to Occasion("روز قانون اساسی", false, "📜"),
    Pair(9, 16) to Occasion("روز دانشجو", false, "🎓"),
    Pair(9, 25) to Occasion("روز پژوهش و فناوری", false, "🔬"),
    Pair(9, 26) to Occasion("روز حمل و نقل", false, "🚚"),
    Pair(9, 30) to Occasion("شب یلدا", false, "🍉"),
    Pair(10, 1) to Occasion("روز میلاد خورشید؛ جشن دیگان", false, "🌞"),
    Pair(10, 5) to Occasion("روز ایمنی در برابر زلزله", false, "🏠"),
    Pair(10, 9) to Occasion("روز بصیرت و میثاق امت با ولایت", false, "🕯️"),
    Pair(10, 13) to Occasion("شهادت سردار سلیمانی", false, "🏴"),
    Pair(10, 19) to Occasion("قیام خونین مردم قم", false, "🏴"),
    Pair(11, 12) to Occasion("بازگشت امام خمینی", false, "🕊️"),
    Pair(11, 19) to Occasion("روز نیروی هوایی", false, "✈️"),
    Pair(11, 22) to Occasion("پیروزی انقلاب اسلامی ایران", true, "🎉"),
    Pair(11, 29) to Occasion("قیام مردم تبریز", false, "🏴"),
    Pair(12, 5) to Occasion("روز بزرگداشت خواجه نصیرالدین طوسی و روز مهندس", false, "⚙️"),
    Pair(12, 14) to Occasion("روز احسان و نیکوکاری", false, "🤝"),
    Pair(12, 15) to Occasion("روز درختکاری", false, "🌳"),
    Pair(12, 22) to Occasion("روز بزرگداشت شهدا", false, "🏴"),
    Pair(12, 29) to Occasion("روز ملی شدن صنعت نفت ایران", true, "🎉")
)

    private val LUNAR: Map<Pair<Int, Int>, Occasion> = mapOf(
    Pair(1, 1) to Occasion("آغاز سال هجری قمری", false, "📅"),
    Pair(1, 9) to Occasion("تاسوعای حسینی", true, "🏴"),
    Pair(1, 10) to Occasion("عاشورای حسینی", true, "🏴"),
    Pair(1, 12) to Occasion("شهادت امام سجاد", false, "🏴"),
    Pair(2, 1) to Occasion("هجرت پیامبر اکرم از مکه به مدینه", false, "🕋"),
    Pair(2, 20) to Occasion("اربعین حسینی", true, "🏴"),
    Pair(2, 28) to Occasion("رحلت رسول اکرم و شهادت امام حسن مجتبی", true, "🏴"),
    Pair(3, 8) to Occasion("شهادت امام حسن عسکری", true, "🏴"),
    Pair(3, 9) to Occasion("آغاز امامت حضرت مهدی", false, "🌙"),
    Pair(3, 12) to Occasion("میلاد رسول اکرم به روایت اهل سنت", false, "🎉"),
    Pair(3, 17) to Occasion("میلاد رسول اکرم و امام جعفر صادق", true, "🎉"),
    Pair(4, 8) to Occasion("ولادت امام حسن عسکری", false, "🎉"),
    Pair(4, 10) to Occasion("وفات حضرت معصومه", false, "🏴"),
    Pair(4, 13) to Occasion("شهادت حضرت فاطمه زهرا (روایت ۷۵ روز)", false, "🏴"),
    Pair(5, 5) to Occasion("ولادت حضرت زینب و روز پرستار", false, "🌸"),
    Pair(6, 3) to Occasion("شهادت حضرت فاطمه زهرا", true, "🏴"),
    Pair(6, 20) to Occasion("ولادت حضرت فاطمه زهرا و روز مادر", false, "🌸"),
    Pair(7, 1) to Occasion("میلاد امام محمد باقر", false, "🎉"),
    Pair(7, 3) to Occasion("شهادت امام علی النقی", false, "🏴"),
    Pair(7, 10) to Occasion("میلاد امام محمد تقی", false, "🎉"),
    Pair(7, 13) to Occasion("میلاد امام علی", true, "🎉"),
    Pair(7, 15) to Occasion("وفات حضرت زینب", false, "🏴"),
    Pair(7, 25) to Occasion("شهادت امام موسی کاظم", false, "🏴"),
    Pair(7, 27) to Occasion("مبعث رسول اکرم", true, "🎉"),
    Pair(8, 3) to Occasion("میلاد امام حسین و روز پاسدار", false, "🎉"),
    Pair(8, 4) to Occasion("میلاد حضرت ابوالفضل و روز جانباز", false, "🎉"),
    Pair(8, 5) to Occasion("میلاد امام زین‌العابدین", false, "🎉"),
    Pair(8, 11) to Occasion("میلاد حضرت علی‌اکبر و روز جوان", false, "🎉"),
    Pair(8, 15) to Occasion("میلاد حضرت مهدی", true, "🎉"),
    Pair(9, 15) to Occasion("ولادت امام حسن مجتبی", false, "🎉"),
    Pair(9, 19) to Occasion("ضربت خوردن امام علی", true, "🏴"),
    Pair(9, 21) to Occasion("شهادت امام علی", true, "🏴"),
    Pair(9, 23) to Occasion("شب قدر", false, "🌙"),
    Pair(10, 1) to Occasion("عید سعید فطر", true, "🎉"),
    Pair(10, 2) to Occasion("عید سعید فطر", true, "🎉"),
    Pair(10, 25) to Occasion("شهادت امام جعفر صادق", true, "🏴"),
    Pair(11, 1) to Occasion("میلاد حضرت معصومه و روز دختر", false, "🌸"),
    Pair(11, 11) to Occasion("میلاد امام رضا", false, "🎉"),
    Pair(12, 7) to Occasion("شهادت امام محمد باقر", false, "🏴"),
    Pair(12, 9) to Occasion("روز عرفه", false, "🕋"),
    Pair(12, 10) to Occasion("عید سعید قربان", true, "🎉"),
    Pair(12, 15) to Occasion("ولادت امام علی النقی", false, "🎉"),
    Pair(12, 18) to Occasion("عید سعید غدیر خم", true, "🎉"),
    Pair(12, 20) to Occasion("ولادت امام موسی کاظم", false, "🎉")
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
