package com.mrthirteen.clockwidget

import android.content.Context

/**
 * The city whose prayer (azan) times the widget chip shows.
 *
 * This is INDEPENDENT of the widget timezone (ZoneStore): the user picks
 * the azan city separately in the app («شهر اذان» spinner in MainActivity).
 * Stored by Persian city name in SharedPreferences; default is Tehran.
 *
 * Coordinates are city centres, accurate to ~0.01° (about 1 km) — good
 * enough for prayer times, which the offline MWL formula in PrayerTimes
 * only computes approximately anyway (± a few minutes vs the official
 * timetable). All Iranian cities use Asia/Tehran.
 *
 * Notes:
 * - «ماهشهر» and «بندر ماهشهر» are the same city: listed once, as
 *   «بندر ماهشهر».
 * - «دشتستان» is a county, not a city: its centre, برازجان, is listed.
 * - World-city coordinates are the v1.1 PrayerTimes values, kept as-is
 *   (e.g. «دهلی» keeps Delhi's coordinates, «پکن» Shanghai's, matching
 *   the ZoneStore labels they came with).
 */
data class AzanCity(
    val name: String,
    val lat: Double,
    val lon: Double,
    val zoneId: String
)

object AzanCities {

    private const val PREFS = "azan_prefs"
    private const val KEY_CITY = "azan_city_name"
    private const val IRAN_ZONE = "Asia/Tehran"

    /** 31 provincial capitals first, then the other major Iranian cities. */
    val IRANIAN_CITIES: List<AzanCity> = listOf(
        AzanCity("تهران", 35.69, 51.39, IRAN_ZONE),
        AzanCity("مشهد", 36.26, 59.61, IRAN_ZONE),
        AzanCity("اصفهان", 32.66, 51.68, IRAN_ZONE),
        AzanCity("شیراز", 29.59, 52.58, IRAN_ZONE),
        AzanCity("تبریز", 38.08, 46.29, IRAN_ZONE),
        AzanCity("اهواز", 31.32, 48.67, IRAN_ZONE),
        AzanCity("قم", 34.64, 50.88, IRAN_ZONE),
        AzanCity("کرج", 35.84, 50.94, IRAN_ZONE),
        AzanCity("کرمانشاه", 34.31, 47.07, IRAN_ZONE),
        AzanCity("ارومیه", 37.55, 45.08, IRAN_ZONE),
        AzanCity("رشت", 37.28, 49.59, IRAN_ZONE),
        AzanCity("زاهدان", 29.50, 60.86, IRAN_ZONE),
        AzanCity("کرمان", 30.28, 57.07, IRAN_ZONE),
        AzanCity("یزد", 31.90, 54.37, IRAN_ZONE),
        AzanCity("بندرعباس", 27.19, 56.27, IRAN_ZONE),
        AzanCity("اردبیل", 38.25, 48.30, IRAN_ZONE),
        AzanCity("همدان", 34.80, 48.51, IRAN_ZONE),
        AzanCity("زنجان", 36.68, 48.48, IRAN_ZONE),
        AzanCity("سمنان", 35.58, 53.38, IRAN_ZONE),
        AzanCity("قزوین", 36.27, 50.00, IRAN_ZONE),
        AzanCity("سنندج", 35.31, 46.99, IRAN_ZONE),
        AzanCity("خرم‌آباد", 33.49, 48.35, IRAN_ZONE),
        AzanCity("ایلام", 33.64, 46.42, IRAN_ZONE),
        AzanCity("بوشهر", 28.92, 50.83, IRAN_ZONE),
        AzanCity("شهرکرد", 32.33, 50.85, IRAN_ZONE),
        AzanCity("بیرجند", 32.87, 59.22, IRAN_ZONE),
        AzanCity("بجنورد", 37.47, 57.33, IRAN_ZONE),
        AzanCity("ساری", 36.56, 53.06, IRAN_ZONE),
        AzanCity("یاسوج", 30.67, 51.59, IRAN_ZONE),
        AzanCity("گرگان", 36.84, 54.44, IRAN_ZONE),
        AzanCity("اراک", 34.09, 49.69, IRAN_ZONE),
        AzanCity("نیشابور", 36.21, 58.79, IRAN_ZONE),
        AzanCity("سبزوار", 36.21, 57.68, IRAN_ZONE),
        AzanCity("کاشان", 33.98, 51.45, IRAN_ZONE),
        AzanCity("نجف‌آباد", 32.63, 51.37, IRAN_ZONE),
        AzanCity("خمینی‌شهر", 32.69, 51.52, IRAN_ZONE),
        AzanCity("ساوه", 35.02, 50.36, IRAN_ZONE),
        AzanCity("بروجرد", 33.89, 48.75, IRAN_ZONE),
        AzanCity("دزفول", 32.38, 48.40, IRAN_ZONE),
        AzanCity("آبادان", 30.34, 48.29, IRAN_ZONE),
        AzanCity("خرمشهر", 30.43, 48.18, IRAN_ZONE),
        AzanCity("بندر ماهشهر", 30.56, 49.19, IRAN_ZONE),
        AzanCity("سیرجان", 29.44, 55.68, IRAN_ZONE),
        AzanCity("رفسنجان", 30.40, 55.99, IRAN_ZONE),
        AzanCity("جیرفت", 28.68, 57.74, IRAN_ZONE),
        AzanCity("بابل", 36.55, 52.68, IRAN_ZONE),
        AzanCity("آمل", 36.47, 52.35, IRAN_ZONE),
        AzanCity("قائم‌شهر", 36.46, 52.86, IRAN_ZONE),
        AzanCity("تنکابن", 36.82, 50.87, IRAN_ZONE),
        AzanCity("لاهیجان", 37.21, 50.01, IRAN_ZONE),
        AzanCity("انزلی", 37.47, 49.46, IRAN_ZONE),
        AzanCity("مراغه", 37.40, 46.23, IRAN_ZONE),
        AzanCity("مرند", 38.43, 45.77, IRAN_ZONE),
        AzanCity("میاندوآب", 36.97, 46.10, IRAN_ZONE),
        AzanCity("مهاباد", 36.77, 45.72, IRAN_ZONE),
        AzanCity("بوکان", 36.52, 46.21, IRAN_ZONE),
        AzanCity("سقز", 36.25, 46.27, IRAN_ZONE),
        AzanCity("مریوان", 35.53, 46.18, IRAN_ZONE),
        AzanCity("کاشمر", 35.24, 58.46, IRAN_ZONE),
        AzanCity("تربت حیدریه", 35.28, 59.22, IRAN_ZONE),
        AzanCity("شاهرود", 36.42, 54.98, IRAN_ZONE),
        AzanCity("دامغان", 36.17, 54.35, IRAN_ZONE),
        AzanCity("گرمسار", 35.22, 52.34, IRAN_ZONE),
        AzanCity("تاکستان", 36.07, 49.70, IRAN_ZONE),
        AzanCity("ملایر", 34.30, 48.82, IRAN_ZONE),
        AzanCity("تویسرکان", 34.55, 48.45, IRAN_ZONE),
        AzanCity("نهاوند", 34.19, 48.38, IRAN_ZONE),
        AzanCity("بروجن", 32.57, 51.29, IRAN_ZONE),
        AzanCity("دلیجان", 33.99, 50.68, IRAN_ZONE),
        AzanCity("محلات", 33.91, 50.45, IRAN_ZONE),
        AzanCity("خرم‌دره", 36.20, 49.19, IRAN_ZONE),
        AzanCity("ابهر", 36.15, 49.22, IRAN_ZONE),
        AzanCity("میانه", 37.42, 47.71, IRAN_ZONE),
        AzanCity("اهر", 38.48, 47.07, IRAN_ZONE),
        AzanCity("سراب", 37.94, 47.54, IRAN_ZONE),
        AzanCity("پارس‌آباد", 39.65, 47.92, IRAN_ZONE),
        AzanCity("خلخال", 37.62, 48.53, IRAN_ZONE),
        AzanCity("گنبد کاووس", 37.25, 55.17, IRAN_ZONE),
        AzanCity("علی‌آباد کتول", 36.91, 54.87, IRAN_ZONE),
        AzanCity("بهشهر", 36.69, 53.55, IRAN_ZONE),
        AzanCity("نکا", 36.65, 53.30, IRAN_ZONE),
        AzanCity("چالوس", 36.65, 51.42, IRAN_ZONE),
        AzanCity("نوشهر", 36.65, 51.50, IRAN_ZONE),
        AzanCity("رامسر", 36.92, 50.64, IRAN_ZONE),
        AzanCity("بانه", 35.99, 45.89, IRAN_ZONE),
        AzanCity("سردشت", 36.16, 45.48, IRAN_ZONE),
        AzanCity("پیرانشهر", 36.70, 45.14, IRAN_ZONE),
        AzanCity("نقده", 36.95, 45.39, IRAN_ZONE),
        AzanCity("تکاب", 36.40, 47.11, IRAN_ZONE),
        AzanCity("شاهین‌دژ", 36.68, 46.57, IRAN_ZONE),
        AzanCity("اسلام‌آباد غرب", 34.11, 46.60, IRAN_ZONE),
        AzanCity("کنگاور", 34.50, 47.97, IRAN_ZONE),
        AzanCity("صحنه", 34.48, 47.68, IRAN_ZONE),
        AzanCity("دهدشت", 30.79, 50.56, IRAN_ZONE),
        AzanCity("گچساران", 30.36, 50.80, IRAN_ZONE),
        AzanCity("نورآباد", 34.07, 47.97, IRAN_ZONE),
        AzanCity("کازرون", 29.62, 51.65, IRAN_ZONE),
        AzanCity("مرودشت", 29.87, 52.80, IRAN_ZONE),
        AzanCity("جهرم", 28.50, 53.56, IRAN_ZONE),
        AzanCity("فسا", 28.94, 53.65, IRAN_ZONE),
        AzanCity("لار", 27.68, 54.34, IRAN_ZONE),
        AzanCity("داراب", 28.77, 54.54, IRAN_ZONE),
        AzanCity("نی‌ریز", 29.20, 54.33, IRAN_ZONE),
        AzanCity("اقلید", 30.89, 52.68, IRAN_ZONE),
        AzanCity("آباده", 31.19, 52.65, IRAN_ZONE),
        AzanCity("زرین‌شهر", 32.39, 51.19, IRAN_ZONE),
        AzanCity("مبارکه", 32.35, 51.51, IRAN_ZONE),
        AzanCity("شهرضا", 32.01, 51.86, IRAN_ZONE),
        AzanCity("گلپایگان", 33.45, 50.29, IRAN_ZONE),
        AzanCity("خوانسار", 33.22, 50.32, IRAN_ZONE),
        AzanCity("نائین", 32.86, 53.09, IRAN_ZONE),
        AzanCity("اردکان", 32.31, 54.02, IRAN_ZONE),
        AzanCity("میبد", 32.22, 54.02, IRAN_ZONE),
        AzanCity("تفت", 31.74, 54.21, IRAN_ZONE),
        AzanCity("بافق", 31.60, 55.40, IRAN_ZONE),
        AzanCity("طبس", 33.60, 56.93, IRAN_ZONE),
        AzanCity("فردوس", 34.02, 58.17, IRAN_ZONE),
        AzanCity("قائن", 33.73, 59.18, IRAN_ZONE),
        AzanCity("نهبندان", 31.54, 60.04, IRAN_ZONE),
        AzanCity("سراوان", 27.37, 62.33, IRAN_ZONE),
        AzanCity("ایرانشهر", 27.20, 60.68, IRAN_ZONE),
        AzanCity("چابهار", 25.29, 60.64, IRAN_ZONE),
        AzanCity("کنارک", 25.36, 60.39, IRAN_ZONE),
        AzanCity("خاش", 28.22, 61.21, IRAN_ZONE),
        AzanCity("زابل", 31.03, 61.49, IRAN_ZONE),
        AzanCity("بم", 29.11, 58.36, IRAN_ZONE),
        AzanCity("زرند", 30.81, 56.56, IRAN_ZONE),
        AzanCity("بردسیر", 29.93, 56.58, IRAN_ZONE),
        AzanCity("کهنوج", 27.95, 57.70, IRAN_ZONE),
        AzanCity("میناب", 27.15, 57.08, IRAN_ZONE),
        AzanCity("رودان", 27.44, 57.19, IRAN_ZONE),
        AzanCity("قشم", 26.95, 56.27, IRAN_ZONE),
        AzanCity("کیش", 26.56, 53.98, IRAN_ZONE),
        AzanCity("بندر لنگه", 26.56, 54.88, IRAN_ZONE),
        AzanCity("بندر کنگ", 26.59, 54.94, IRAN_ZONE),
        AzanCity("عسلویه", 27.47, 52.61, IRAN_ZONE),
        AzanCity("جم", 27.83, 52.33, IRAN_ZONE),
        AzanCity("برازجان", 29.27, 51.21, IRAN_ZONE),
        AzanCity("گناوه", 29.58, 50.52, IRAN_ZONE),
        AzanCity("دیلم", 30.06, 50.16, IRAN_ZONE),
        AzanCity("بهبهان", 30.59, 50.24, IRAN_ZONE),
        AzanCity("رامهرمز", 31.28, 49.60, IRAN_ZONE),
        AzanCity("شوشتر", 32.04, 48.85, IRAN_ZONE),
        AzanCity("مسجدسلیمان", 31.96, 49.30, IRAN_ZONE),
        AzanCity("ایذه", 31.83, 49.87, IRAN_ZONE),
        AzanCity("باغ‌ملک", 31.53, 49.89, IRAN_ZONE),
        AzanCity("امیدیه", 30.76, 49.71, IRAN_ZONE),
        AzanCity("آغاجاری", 30.70, 49.82, IRAN_ZONE),
        AzanCity("شادگان", 30.65, 48.67, IRAN_ZONE),
        AzanCity("سوسنگرد", 31.56, 48.18, IRAN_ZONE),
        AzanCity("هویزه", 31.46, 48.07, IRAN_ZONE),
        AzanCity("اندیمشک", 32.45, 48.36, IRAN_ZONE),
        AzanCity("شوش", 32.19, 48.25, IRAN_ZONE),
        AzanCity("گتوند", 32.25, 48.82, IRAN_ZONE),
        AzanCity("لالی", 32.33, 49.09, IRAN_ZONE),
        AzanCity("رامشیر", 30.89, 49.41, IRAN_ZONE),
        AzanCity("هندیجان", 30.24, 49.71, IRAN_ZONE)
    )

    /** World cities from v1.1 (Tehran already first above, so excluded). */
    val WORLD_CITIES: List<AzanCity> = listOf(
        AzanCity("لندن", 51.51, -0.13, "Europe/London"),
        AzanCity("پاریس", 48.86, 2.35, "Europe/Paris"),
        AzanCity("برلین", 52.52, 13.41, "Europe/Berlin"),
        AzanCity("استانبول", 41.01, 28.98, "Europe/Istanbul"),
        AzanCity("مسکو", 55.76, 37.62, "Europe/Moscow"),
        AzanCity("دبی", 25.20, 55.27, "Asia/Dubai"),
        AzanCity("دوحه", 25.29, 51.53, "Asia/Qatar"),
        AzanCity("ریاض", 24.71, 46.68, "Asia/Riyadh"),
        AzanCity("بغداد", 33.32, 44.37, "Asia/Baghdad"),
        AzanCity("کابل", 34.56, 69.21, "Asia/Kabul"),
        AzanCity("کراچی", 24.86, 67.00, "Asia/Karachi"),
        AzanCity("دهلی", 28.61, 77.21, "Asia/Kolkata"),
        AzanCity("بانکوک", 13.76, 100.50, "Asia/Bangkok"),
        AzanCity("سنگاپور", 1.35, 103.82, "Asia/Singapore"),
        AzanCity("پکن", 31.23, 121.47, "Asia/Shanghai"),
        AzanCity("سئول", 37.57, 126.98, "Asia/Seoul"),
        AzanCity("توکیو", 35.68, 139.65, "Asia/Tokyo"),
        AzanCity("سیدنی", -33.87, 151.21, "Australia/Sydney"),
        AzanCity("قاهره", 30.04, 31.24, "Africa/Cairo"),
        AzanCity("لاگوس", 6.52, 3.38, "Africa/Lagos"),
        AzanCity("تورنتو", 43.65, -79.38, "America/Toronto"),
        AzanCity("نیویورک", 40.71, -74.01, "America/New_York"),
        AzanCity("شیکاگو", 41.88, -87.63, "America/Chicago"),
        AzanCity("مکزیکوسیتی", 19.43, -99.13, "America/Mexico_City"),
        AzanCity("لس‌آنجلس", 34.05, -118.24, "America/Los_Angeles"),
        AzanCity("سائوپائولو", -23.56, -46.64, "America/Sao_Paulo")
    )

    /** Picker order: all Iranian cities, then the world cities. */
    val ALL_CITIES: List<AzanCity> = IRANIAN_CITIES + WORLD_CITIES

    /** The 31 provinces, in the order the picker shows them. */
    val PROVINCES: List<String> = listOf(
        "تهران", "خراسان رضوی", "اصفهان", "فارس", "آذربایجان شرقی",
        "خوزستان", "قم", "البرز", "کرمانشاه", "آذربایجان غربی",
        "گیلان", "سیستان و بلوچستان", "کرمان", "یزد", "هرمزگان",
        "اردبیل", "همدان", "زنجان", "سمنان", "قزوین",
        "کردستان", "لرستان", "ایلام", "بوشهر", "چهارمحال و بختیاری",
        "خراسان جنوبی", "خراسان شمالی", "مازندران",
        "کهگیلویه و بویراحمد", "گلستان", "مرکزی"
    )

    const val WORLD_GROUP = "شهرهای جهان"

    /**
     * Every Iranian city -> its province. Exactly 157 entries, one per
     * city in IRANIAN_CITIES, verified by script (see report): no city
     * missing, none in two provinces. Capitals are listed first in
     * each province.
     */
    val CITY_PROVINCE: Map<String, String> = mapOf(
        // تهران
        "تهران" to "تهران",
        // خراسان رضوی
        "مشهد" to "خراسان رضوی",
        "نیشابور" to "خراسان رضوی",
        "سبزوار" to "خراسان رضوی",
        "کاشمر" to "خراسان رضوی",
        "تربت حیدریه" to "خراسان رضوی",
        // اصفهان
        "اصفهان" to "اصفهان",
        "کاشان" to "اصفهان",
        "نجف‌آباد" to "اصفهان",
        "خمینی‌شهر" to "اصفهان",
        "زرین‌شهر" to "اصفهان",
        "مبارکه" to "اصفهان",
        "شهرضا" to "اصفهان",
        "گلپایگان" to "اصفهان",
        "خوانسار" to "اصفهان",
        "نائین" to "اصفهان",
        // فارس
        "شیراز" to "فارس",
        "کازرون" to "فارس",
        "مرودشت" to "فارس",
        "جهرم" to "فارس",
        "فسا" to "فارس",
        "لار" to "فارس",
        "داراب" to "فارس",
        "نی‌ریز" to "فارس",
        "اقلید" to "فارس",
        "آباده" to "فارس",
        // آذربایجان شرقی
        "تبریز" to "آذربایجان شرقی",
        "مراغه" to "آذربایجان شرقی",
        "مرند" to "آذربایجان شرقی",
        "میانه" to "آذربایجان شرقی",
        "اهر" to "آذربایجان شرقی",
        "سراب" to "آذربایجان شرقی",
        // خوزستان
        "اهواز" to "خوزستان",
        "دزفول" to "خوزستان",
        "آبادان" to "خوزستان",
        "خرمشهر" to "خوزستان",
        "بندر ماهشهر" to "خوزستان",
        "بهبهان" to "خوزستان",
        "رامهرمز" to "خوزستان",
        "شوشتر" to "خوزستان",
        "مسجدسلیمان" to "خوزستان",
        "ایذه" to "خوزستان",
        "باغ‌ملک" to "خوزستان",
        "امیدیه" to "خوزستان",
        "آغاجاری" to "خوزستان",
        "شادگان" to "خوزستان",
        "سوسنگرد" to "خوزستان",
        "هویزه" to "خوزستان",
        "اندیمشک" to "خوزستان",
        "شوش" to "خوزستان",
        "گتوند" to "خوزستان",
        "لالی" to "خوزستان",
        "رامشیر" to "خوزستان",
        "هندیجان" to "خوزستان",
        // قم
        "قم" to "قم",
        // البرز
        "کرج" to "البرز",
        // کرمانشاه
        "کرمانشاه" to "کرمانشاه",
        "اسلام‌آباد غرب" to "کرمانشاه",
        "کنگاور" to "کرمانشاه",
        "صحنه" to "کرمانشاه",
        // آذربایجان غربی
        "ارومیه" to "آذربایجان غربی",
        "میاندوآب" to "آذربایجان غربی",
        "مهاباد" to "آذربایجان غربی",
        "بوکان" to "آذربایجان غربی",
        "سردشت" to "آذربایجان غربی",
        "پیرانشهر" to "آذربایجان غربی",
        "نقده" to "آذربایجان غربی",
        "تکاب" to "آذربایجان غربی",
        "شاهین‌دژ" to "آذربایجان غربی",
        // گیلان
        "رشت" to "گیلان",
        "لاهیجان" to "گیلان",
        "انزلی" to "گیلان",
        // سیستان و بلوچستان
        "زاهدان" to "سیستان و بلوچستان",
        "سراوان" to "سیستان و بلوچستان",
        "ایرانشهر" to "سیستان و بلوچستان",
        "چابهار" to "سیستان و بلوچستان",
        "کنارک" to "سیستان و بلوچستان",
        "خاش" to "سیستان و بلوچستان",
        "زابل" to "سیستان و بلوچستان",
        // کرمان
        "کرمان" to "کرمان",
        "سیرجان" to "کرمان",
        "رفسنجان" to "کرمان",
        "جیرفت" to "کرمان",
        "بم" to "کرمان",
        "زرند" to "کرمان",
        "بردسیر" to "کرمان",
        "کهنوج" to "کرمان",
        // یزد
        "یزد" to "یزد",
        "اردکان" to "یزد",
        "میبد" to "یزد",
        "تفت" to "یزد",
        "بافق" to "یزد",
        // هرمزگان
        "بندرعباس" to "هرمزگان",
        "میناب" to "هرمزگان",
        "رودان" to "هرمزگان",
        "قشم" to "هرمزگان",
        "کیش" to "هرمزگان",
        "بندر لنگه" to "هرمزگان",
        "بندر کنگ" to "هرمزگان",
        // اردبیل
        "اردبیل" to "اردبیل",
        "پارس‌آباد" to "اردبیل",
        "خلخال" to "اردبیل",
        // همدان
        "همدان" to "همدان",
        "ملایر" to "همدان",
        "تویسرکان" to "همدان",
        "نهاوند" to "همدان",
        // زنجان
        "زنجان" to "زنجان",
        "خرم‌دره" to "زنجان",
        "ابهر" to "زنجان",
        // سمنان
        "سمنان" to "سمنان",
        "شاهرود" to "سمنان",
        "دامغان" to "سمنان",
        "گرمسار" to "سمنان",
        // قزوین
        "قزوین" to "قزوین",
        "تاکستان" to "قزوین",
        // کردستان
        "سنندج" to "کردستان",
        "سقز" to "کردستان",
        "مریوان" to "کردستان",
        "بانه" to "کردستان",
        // لرستان
        "خرم‌آباد" to "لرستان",
        "بروجرد" to "لرستان",
        "نورآباد" to "لرستان",
        // ایلام
        "ایلام" to "ایلام",
        // بوشهر
        "بوشهر" to "بوشهر",
        "عسلویه" to "بوشهر",
        "جم" to "بوشهر",
        "برازجان" to "بوشهر",
        "گناوه" to "بوشهر",
        "دیلم" to "بوشهر",
        // چهارمحال و بختیاری
        "شهرکرد" to "چهارمحال و بختیاری",
        "بروجن" to "چهارمحال و بختیاری",
        // خراسان جنوبی
        "بیرجند" to "خراسان جنوبی",
        "طبس" to "خراسان جنوبی",
        "فردوس" to "خراسان جنوبی",
        "قائن" to "خراسان جنوبی",
        "نهبندان" to "خراسان جنوبی",
        // خراسان شمالی
        "بجنورد" to "خراسان شمالی",
        // مازندران
        "ساری" to "مازندران",
        "بابل" to "مازندران",
        "آمل" to "مازندران",
        "قائم‌شهر" to "مازندران",
        "تنکابن" to "مازندران",
        "بهشهر" to "مازندران",
        "نکا" to "مازندران",
        "چالوس" to "مازندران",
        "نوشهر" to "مازندران",
        "رامسر" to "مازندران",
        // کهگیلویه و بویراحمد
        "یاسوج" to "کهگیلویه و بویراحمد",
        "دهدشت" to "کهگیلویه و بویراحمد",
        "گچساران" to "کهگیلویه و بویراحمد",
        // گلستان
        "گرگان" to "گلستان",
        "گنبد کاووس" to "گلستان",
        "علی‌آباد کتول" to "گلستان",
        // مرکزی
        "اراک" to "مرکزی",
        "ساوه" to "مرکزی",
        "دلیجان" to "مرکزی",
        "محلات" to "مرکزی"
    )

    /**
     * Grouped picker model: 31 provinces (each with its cities, capital
     * first) + one «شهرهای جهان» group with the 26 world cities.
     * Every one of the 183 cities is in exactly one group.
     */
    val GROUPS: List<Pair<String, List<AzanCity>>> =
        PROVINCES.map { province ->
            province to IRANIAN_CITIES.filter { CITY_PROVINCE[it.name] == province }
        }.filter { it.second.isNotEmpty() } +
            listOf(WORLD_GROUP to WORLD_CITIES)

    /** The group (province, or «شهرهای جهان») a saved city belongs to. */
    fun groupOfCity(name: String): String =
        CITY_PROVINCE[name] ?: if (WORLD_CITIES.any { it.name == name }) WORLD_GROUP else PROVINCES[0]

    fun getAzanCityName(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_CITY, "تهران") ?: "تهران"

    fun getAzanCity(context: Context): AzanCity {
        val name = getAzanCityName(context)
        return ALL_CITIES.firstOrNull { it.name == name } ?: ALL_CITIES[0]
    }

    fun setAzanCity(context: Context, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_CITY, name).apply()
    }
}
