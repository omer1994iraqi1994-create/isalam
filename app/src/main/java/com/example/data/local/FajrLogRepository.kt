package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

data class FajrStats(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalPrayedDays: Int = 0,
    val weeklyPrayedCount: Int = 0,
    val weeklyRatePercent: Int = 0,
    val monthlyPrayedCount: Int = 0,
    val monthlyRatePercent: Int = 0,
    val logsByDate: Map<String, FajrLogEntity> = emptyMap()
)

class FajrLogRepository(private val dao: FajrLogDao) {

    val allLogsFlow: Flow<List<FajrLogEntity>> = dao.observeAllLogs()

    fun observeStats(today: LocalDate = LocalDate.now()): Flow<FajrStats> {
        return allLogsFlow.map { list -> computeStats(list, today) }
    }

    suspend fun recordWakeUp(
        dateIso: String,
        status: FajrWakeStatus,
        wokeUpMillis: Long,
        fajrTimeMillis: Long,
        cityName: String
    ) {
        dao.upsertLog(
            FajrLogEntity(
                dateIso = dateIso,
                status = status.code,
                wokeUpTimeMillis = wokeUpMillis,
                fajrTimeMillis = fajrTimeMillis,
                cityName = cityName
            )
        )
    }

    suspend fun removeLog(dateIso: String) {
        dao.deleteByDate(dateIso)
    }

    companion object {
        fun computeStats(logs: List<FajrLogEntity>, today: LocalDate): FajrStats {
            val map = logs.associateBy { it.dateIso }
            val completedDates = logs
                .filter { it.status == FajrWakeStatus.PRAYED.code || it.status == FajrWakeStatus.SNOOZED.code }
                .mapNotNull { runCatching { LocalDate.parse(it.dateIso) }.getOrNull() }
                .toSet()

            // Current streak: count backwards from today (or yesterday if today not logged yet)
            var currentStreak = 0
            var cursor = if (completedDates.contains(today)) today else today.minusDays(1)
            while (completedDates.contains(cursor)) {
                currentStreak++
                cursor = cursor.minusDays(1)
            }

            // Best streak across all recorded dates
            val sortedDates = completedDates.sorted()
            var bestStreak = 0
            var run = 0
            var prev: LocalDate? = null
            for (d in sortedDates) {
                run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
                if (run > bestStreak) bestStreak = run
                prev = d
            }

            // Last 7 days
            var weeklyCount = 0
            for (i in 0 until 7) {
                if (completedDates.contains(today.minusDays(i.toLong()))) weeklyCount++
            }

            // Last 30 days
            var monthlyCount = 0
            for (i in 0 until 30) {
                if (completedDates.contains(today.minusDays(i.toLong()))) monthlyCount++
            }

            return FajrStats(
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                totalPrayedDays = completedDates.size,
                weeklyPrayedCount = weeklyCount,
                weeklyRatePercent = ((weeklyCount / 7.0) * 100).toInt().coerceIn(0, 100),
                monthlyPrayedCount = monthlyCount,
                monthlyRatePercent = ((monthlyCount / 30.0) * 100).toInt().coerceIn(0, 100),
                logsByDate = map
            )
        }
    }
}
