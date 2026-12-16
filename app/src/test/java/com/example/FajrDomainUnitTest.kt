package com.example

import com.example.data.local.FajrLogEntity
import com.example.data.local.FajrLogRepository
import com.example.data.local.FajrWakeStatus
import com.example.domain.model.CalculationMethod
import com.example.domain.model.SupportedCities
import com.example.domain.prayer.FajrCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class FajrDomainUnitTest {

    @Test
    fun mosul_fajr_and_sunrise_are_astronomically_valid() {
        val mosul = SupportedCities.defaultCity
        val date = LocalDate.of(2026, 6, 15)
        val times = FajrCalculator.calculateDayTimes(
            date = date,
            latitude = mosul.latitude,
            longitude = mosul.longitude,
            timeZoneId = mosul.timeZoneId,
            method = CalculationMethod.IRAQ_SUNNI_ENDOWMENT
        )
        assertTrue("Fajr must be before sunrise", times.fajrZoned.isBefore(times.sunriseZoned))
        assertTrue("Mosul June Fajr hour should be between 2 and 4 AM", times.fajrZoned.hour in 2..4)
        assertTrue("Mosul June Sunrise hour should be between 4 and 6 AM", times.sunriseZoned.hour in 4..6)
    }

    @Test
    fun next_fajr_rolls_over_to_tomorrow_when_today_fajr_passed() {
        val baghdad = SupportedCities.allCities.first { it.id == "baghdad" }
        val zone = ZoneId.of(baghdad.timeZoneId)
        val noonMillis = LocalDate.of(2026, 12, 16).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()

        val snapshot = FajrCalculator.calculateScheduleSnapshot(
            nowMillis = noonMillis,
            latitude = baghdad.latitude,
            longitude = baghdad.longitude,
            timeZoneId = baghdad.timeZoneId,
            method = CalculationMethod.IRAQ_SUNNI_ENDOWMENT
        )

        assertEquals(LocalDate.of(2026, 12, 17), snapshot.nextFajrTimes.date)
        assertTrue(snapshot.nextFajrMillis > noonMillis)
    }

    @Test
    fun streak_and_weekly_stats_compute_accurately() {
        val today = LocalDate.of(2026, 12, 16)
        val logs = listOf(
            FajrLogEntity(today.toString(), FajrWakeStatus.PRAYED.code, 0L, 0L, "الموصل"),
            FajrLogEntity(today.minusDays(1).toString(), FajrWakeStatus.SNOOZED.code, 0L, 0L, "الموصل"),
            FajrLogEntity(today.minusDays(2).toString(), FajrWakeStatus.PRAYED.code, 0L, 0L, "الموصل"),
            FajrLogEntity(today.minusDays(3).toString(), FajrWakeStatus.MISSED.code, 0L, 0L, "الموصل"),
            FajrLogEntity(today.minusDays(4).toString(), FajrWakeStatus.PRAYED.code, 0L, 0L, "الموصل")
        )
        val stats = FajrLogRepository.computeStats(logs, today)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertEquals(4, stats.weeklyPrayedCount)
        assertEquals(4, stats.totalPrayedDays)
    }
}
