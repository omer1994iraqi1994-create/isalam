package com.example.domain.prayer

import com.example.domain.model.CalculationMethod
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class FajrDayTimes(
    val date: LocalDate,
    val fajrZoned: ZonedDateTime,
    val sunriseZoned: ZonedDateTime
)

data class FajrScheduleSnapshot(
    val todayTimes: FajrDayTimes,
    val nextFajrTimes: FajrDayTimes
) {
    val nextFajrMillis: Long get() = nextFajrTimes.fajrZoned.toInstant().toEpochMilli()
}

object FajrCalculator {

    fun calculateDayTimes(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        minuteOffset: Int = 0
    ): FajrDayTimes {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrElse { ZoneId.systemDefault() }
        val offsetSeconds = zone.rules.getOffset(date.atTime(5, 0)).totalSeconds
        val tzHours = offsetSeconds / 3600.0

        val jd = julianDay(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (declinationDeg, eqTimeHours) = sunPosition(jd + 0.25) // ~06:00 local

        val solarNoonHours = 12.0 + tzHours - (longitude / 15.0) - eqTimeHours

        val fajrHourAngle = hourAngle(latitude, declinationDeg, method.fajrAngle)
        val fajrHours = solarNoonHours - (fajrHourAngle / 15.0) + (minuteOffset / 60.0)

        val sunriseHourAngle = hourAngle(latitude, declinationDeg, 0.833)
        val sunriseHours = solarNoonHours - (sunriseHourAngle / 15.0)

        return FajrDayTimes(
            date = date,
            fajrZoned = hoursToZonedDateTime(date, fajrHours, zone),
            sunriseZoned = hoursToZonedDateTime(date, sunriseHours, zone)
        )
    }

    fun calculateScheduleSnapshot(
        nowMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        minuteOffset: Int = 0
    ): FajrScheduleSnapshot {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrElse { ZoneId.systemDefault() }
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val todayTimes = calculateDayTimes(today, latitude, longitude, timeZoneId, method, minuteOffset)

        val nextTimes = if (todayTimes.fajrZoned.toInstant().toEpochMilli() > nowMillis) {
            todayTimes
        } else {
            calculateDayTimes(today.plusDays(1), latitude, longitude, timeZoneId, method, minuteOffset)
        }
        return FajrScheduleSnapshot(todayTimes = todayTimes, nextFajrTimes = nextTimes)
    }

    private fun hoursToZonedDateTime(date: LocalDate, hours: Double, zone: ZoneId): ZonedDateTime {
        val normalized = ((hours % 24.0) + 24.0) % 24.0
        val totalSeconds = (normalized * 3600.0).toInt()
        val h = (totalSeconds / 3600).coerceIn(0, 23)
        val m = ((totalSeconds % 3600) / 60).coerceIn(0, 59)
        val s = (totalSeconds % 60).coerceIn(0, 59)
        return date.atTime(h, m, s).atZone(zone)
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val raRad = atan2(cosDeg(e) * sinDeg(l), cosDeg(l))
        val raHours = fixHours(Math.toDegrees(raRad) / 15.0)
        val declDeg = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        val eqTimeHours = (q / 15.0) - raHours
        return declDeg to fixEqTime(eqTimeHours)
    }

    private fun fixEqTime(eq: Double): Double {
        var res = eq
        while (res > 12.0) res -= 24.0
        while (res < -12.0) res += 24.0
        return res
    }

    private fun hourAngle(latitude: Double, declDeg: Double, depressionDeg: Double): Double {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(declDeg)
        val zenRad = Math.toRadians(90.0 + depressionDeg)
        val cosH = (cos(zenRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped))
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHours(h: Double): Double = ((h % 24.0) + 24.0) % 24.0
}
