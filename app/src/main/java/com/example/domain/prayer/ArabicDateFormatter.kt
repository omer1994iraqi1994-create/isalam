package com.example.domain.prayer

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.IslamicCalendar
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

object ArabicDateFormatter {

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val gregorianMonths = listOf(
        "كانون الثاني", "شباط", "آذار", "نيسان",
        "أيار", "حزيران", "تموز", "آب",
        "أيلول", "تشرين الأول", "تشرين الثاني", "كانون الأول"
    )

    fun weekdayNameAr(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.SATURDAY -> "السبت"
        DayOfWeek.SUNDAY -> "الأحد"
        DayOfWeek.MONDAY -> "الاثنين"
        DayOfWeek.TUESDAY -> "الثلاثاء"
        DayOfWeek.WEDNESDAY -> "الأربعاء"
        DayOfWeek.THURSDAY -> "الخميس"
        DayOfWeek.FRIDAY -> "الجمعة"
    }

    fun formatHijriDate(epochMillis: Long, timeZoneId: String): String {
        val tz = android.icu.util.TimeZone.getTimeZone(timeZoneId)
        val locale = android.icu.util.ULocale("ar@calendar=islamic-umalqura")
        val icuCal = IcuCalendar.getInstance(tz, locale).apply {
            timeInMillis = epochMillis
        }
        val day = icuCal.get(IcuCalendar.DAY_OF_MONTH)
        val monthIdx = icuCal.get(IcuCalendar.MONTH).coerceIn(0, 11)
        val year = icuCal.get(IcuCalendar.YEAR)
        return "$day ${hijriMonths[monthIdx]} $year هـ"
    }

    fun formatGregorianDate(zoned: ZonedDateTime): String {
        val dayName = weekdayNameAr(zoned.dayOfWeek)
        val monthName = gregorianMonths[(zoned.monthValue - 1).coerceIn(0, 11)]
        return "$dayName، ${zoned.dayOfMonth} $monthName ${zoned.year} م"
    }

    fun formatTime12Ar(zoned: ZonedDateTime): String {
        val hour24 = zoned.hour
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(java.util.Locale.US, "%02d:%02d %s", hour12, zoned.minute, period)
    }

    fun formatClockWithSeconds(epochMillis: Long, timeZoneId: String): String {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrElse { ZoneId.systemDefault() }
        val z = Instant.ofEpochMilli(epochMillis).atZone(zone)
        val hour24 = z.hour
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(java.util.Locale.US, "%02d:%02d:%02d", hour12, z.minute, z.second)
    }

    fun formatPeriodAr(epochMillis: Long, timeZoneId: String): String {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrElse { ZoneId.systemDefault() }
        val z = Instant.ofEpochMilli(epochMillis).atZone(zone)
        return if (z.hour < 12) "صباحاً" else "مساءً"
    }

    fun formatCountdown(diffMillis: Long): String {
        val totalSec = (diffMillis.coerceAtLeast(0L)) / 1000L
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return String.format(java.util.Locale.US, "%02d:%02d:%02d", h, m, s)
    }
}
