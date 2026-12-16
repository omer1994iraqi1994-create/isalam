package com.example.domain.model

import com.example.R

data class CityInfo(
    val id: String,
    val nameAr: String,
    val regionAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isIraq: Boolean = false
)

object SupportedCities {
    val defaultCity = CityInfo(
        id = "mosul",
        nameAr = "الموصل",
        regionAr = "نينوى",
        countryAr = "العراق",
        latitude = 36.3489,
        longitude = 43.1577,
        timeZoneId = "Asia/Baghdad",
        isIraq = true
    )

    val allCities: List<CityInfo> = listOf(
        defaultCity,
        CityInfo("baghdad", "بغداد", "العاصمة", "العراق", 33.3152, 44.3661, "Asia/Baghdad", true),
        CityInfo("basra", "البصرة", "البصرة", "العراق", 30.5085, 47.7804, "Asia/Baghdad", true),
        CityInfo("erbil", "أربيل", "أربيل", "العراق", 36.1911, 44.0092, "Asia/Baghdad", true),
        CityInfo("kirkuk", "كركوك", "كركوك", "العراق", 35.4681, 44.3922, "Asia/Baghdad", true),
        CityInfo("najaf", "النجف", "النجف", "العراق", 32.0000, 44.3360, "Asia/Baghdad", true),
        CityInfo("karbala", "كربلاء", "كربلاء", "العراق", 32.6160, 44.0249, "Asia/Baghdad", true),
        CityInfo("sulaymaniyah", "السليمانية", "السليمانية", "العراق", 35.5613, 45.4309, "Asia/Baghdad", true),
        CityInfo("duhok", "دهوك", "دهوك", "العراق", 36.8669, 42.9503, "Asia/Baghdad", true),
        CityInfo("ramadi", "الرمادي", "الأنبار", "العراق", 33.4206, 43.3078, "Asia/Baghdad", true),
        CityInfo("fallujah", "الفلوجة", "الأنبار", "العراق", 33.3491, 43.7860, "Asia/Baghdad", true),
        CityInfo("tikrit", "تكريت", "صلاح الدين", "العراق", 34.6158, 43.6786, "Asia/Baghdad", true),
        CityInfo("baqubah", "بعقوبة", "ديالى", "العراق", 33.7486, 44.6438, "Asia/Baghdad", true),
        CityInfo("hillah", "الحلة", "بابل", "العراق", 32.4722, 44.4267, "Asia/Baghdad", true),
        CityInfo("nasiriyah", "الناصرية", "ذي قار", "العراق", 31.0439, 46.2575, "Asia/Baghdad", true),
        CityInfo("kut", "الكوت", "واسط", "العراق", 32.5128, 45.8182, "Asia/Baghdad", true),
        CityInfo("amarah", "العمارة", "ميسان", "العراق", 31.8356, 47.1448, "Asia/Baghdad", true),
        CityInfo("samawah", "السماوة", "المثنى", "العراق", 31.3320, 45.2944, "Asia/Baghdad", true),
        CityInfo("diwaniyah", "الديوانية", "القادسية", "العراق", 31.9929, 44.9255, "Asia/Baghdad", true),
        CityInfo("talafar", "تلعفر", "نينوى", "العراق", 36.3791, 42.4481, "Asia/Baghdad", true),
        CityInfo("makkah", "مكة المكرمة", "مكة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh"),
        CityInfo("madinah", "المدينة المنورة", "المدينة", "السعودية", 24.4672, 39.6111, "Asia/Riyadh"),
        CityInfo("riyadh", "الرياض", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh"),
        CityInfo("jerusalem", "القدس", "فلسطين", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityInfo("amman", "عمّان", "العاصمة", "الأردن", 31.9454, 35.9284, "Asia/Amman"),
        CityInfo("cairo", "القاهرة", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo"),
        CityInfo("damascus", "دمشق", "دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus"),
        CityInfo("kuwait", "مدينة الكويت", "العاصمة", "الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        CityInfo("doha", "الدوحة", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar"),
        CityInfo("dubai", "دبي", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai"),
        CityInfo("abudhabi", "أبوظبي", "أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai"),
        CityInfo("muscat", "مسقط", "مسقط", "عُمان", 23.5880, 58.3829, "Asia/Muscat"),
        CityInfo("istanbul", "إسطنبول", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul")
    )

    fun findNearest(lat: Double, lon: Double): CityInfo? {
        return allCities.minByOrNull { city ->
            val dLat = city.latitude - lat
            val dLon = city.longitude - lon
            dLat * dLat + dLon * dLon
        }?.takeIf { nearest ->
            val dLat = nearest.latitude - lat
            val dLon = nearest.longitude - lon
            (dLat * dLat + dLon * dLon) < 1.2 // ~110km radius match
        }
    }
}

enum class CalculationMethod(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val fajrAngle: Double
) {
    IRAQ_SUNNI_ENDOWMENT(
        id = "iraq",
        titleAr = "ديوان الوقف السني — العراق",
        subtitleAr = "زاوية الفجر ١٨.٠° (معتمدة في الموصل وبغداد والعراق)",
        fajrAngle = 18.0
    ),
    UMM_AL_QURA(
        id = "umm_al_qura",
        titleAr = "تقويم أم القرى — مكة المكرمة",
        subtitleAr = "زاوية الفجر ١٨.٥°",
        fajrAngle = 18.5
    ),
    MUSLIM_WORLD_LEAGUE(
        id = "mwl",
        titleAr = "رابطة العالم الإسلامي",
        subtitleAr = "زاوية الفجر ١٨.٠°",
        fajrAngle = 18.0
    ),
    EGYPTIAN(
        id = "egypt",
        titleAr = "الهيئة المصرية العامة للمساحة",
        subtitleAr = "زاوية الفجر ١٩.٥°",
        fajrAngle = 19.5
    ),
    KARACHI(
        id = "karachi",
        titleAr = "جامعة العلوم الإسلامية — كراتشي",
        subtitleAr = "زاوية الفجر ١٨.٠°",
        fajrAngle = 18.0
    ),
    ISNA(
        id = "isna",
        titleAr = "الجمعية الإسلامية بأمريكا الشمالية",
        subtitleAr = "زاوية الفجر ١٥.٠°",
        fajrAngle = 15.0
    );

    companion object {
        fun fromId(id: String?): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: IRAQ_SUNNI_ENDOWMENT
    }
}

enum class MuezzinVoice(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val rawResId: Int?
) {
    MOSUL(
        id = "mosul",
        titleAr = "مقام الصبا — أذان الموصل والعراق",
        subtitleAr = "نبرة فجرية هادئة وخشوع روحاني",
        rawResId = R.raw.adhan_mosul
    ),
    MAKKAH(
        id = "makkah",
        titleAr = "مقام الحجاز — نداء الحرم المكي",
        subtitleAr = "نداء قوي وواضح للاستيقاظ الفوري",
        rawResId = R.raw.adhan_makkah
    ),
    MADINAH(
        id = "madinah",
        titleAr = "مقام البياتي — المسجد النبوي",
        subtitleAr = "لحن شجي لطيف يبعث الطمأنينة",
        rawResId = R.raw.adhan_madinah
    ),
    AQSA(
        id = "aqsa",
        titleAr = "مقام الراست — المسجد الأقصى",
        subtitleAr = "أداء رصين ومشرق لصلاة الفجر",
        rawResId = R.raw.adhan_aqsa
    ),
    CUSTOM(
        id = "custom",
        titleAr = "ملف صوتي من الجهاز",
        subtitleAr = "اختر تسجيلاً صوتياً خاصاً بك (MP3 / WAV / OGG)",
        rawResId = null
    );

    companion object {
        fun fromId(id: String?): MuezzinVoice =
            entries.firstOrNull { it.id == id } ?: MOSUL
    }
}

enum class ThemeMode(val id: String, val titleAr: String) {
    DARK("dark", "الوضع الليلي الداكن"),
    LIGHT("light", "الوضع النهاري الهادئ"),
    SYSTEM("system", "اتباع نظام الهاتف");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

data class FajrSettings(
    val alarmEnabled: Boolean = true,
    val repeatDaily: Boolean = true,
    val preAlarmMinutes: Int = 10,
    val volumePercent: Int = 85,
    val vibrationEnabled: Boolean = true,
    val selectedVoice: MuezzinVoice = MuezzinVoice.MOSUL,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val cityName: String = SupportedCities.defaultCity.nameAr,
    val regionName: String = SupportedCities.defaultCity.regionAr,
    val countryName: String = SupportedCities.defaultCity.countryAr,
    val latitude: Double = SupportedCities.defaultCity.latitude,
    val longitude: Double = SupportedCities.defaultCity.longitude,
    val timeZoneId: String = SupportedCities.defaultCity.timeZoneId,
    val calculationMethod: CalculationMethod = CalculationMethod.IRAQ_SUNNI_ENDOWMENT,
    val fajrMinuteOffset: Int = 0,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val lastTriggeredDateIso: String = ""
)
