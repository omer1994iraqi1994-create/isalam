package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.domain.model.FajrSettings
import com.example.domain.prayer.ArabicDateFormatter
import com.example.domain.prayer.FajrCalculator

class FajrAlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    /**
     * Schedules the next Fajr alarm (and optional pre-alarm) based on user settings.
     * Returns the scheduled Fajr epoch millis, or null if alarm is disabled.
     */
    fun scheduleFromSettings(settings: FajrSettings, nowMillis: Long = System.currentTimeMillis()): Long? {
        cancelMainAndPreAlarm()
        if (!settings.alarmEnabled) return null

        val snapshot = FajrCalculator.calculateScheduleSnapshot(
            nowMillis = nowMillis,
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneId = settings.timeZoneId,
            method = settings.calculationMethod,
            minuteOffset = settings.fajrMinuteOffset
        )
        val triggerMillis = snapshot.nextFajrMillis
        val fajrTimeText = ArabicDateFormatter.formatTime12Ar(snapshot.nextFajrTimes.fajrZoned)
        val dateIso = snapshot.nextFajrTimes.date.toString()

        val mainIntent = Intent(context, FajrAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_FAJR
            putExtra(FajrAlarmService.EXTRA_CITY_NAME, settings.cityName)
            putExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT, fajrTimeText)
            putExtra(FajrAlarmService.EXTRA_DATE_ISO, dateIso)
            putExtra(FajrAlarmService.EXTRA_FAJR_MILLIS, triggerMillis)
            putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, false)
            putExtra(FajrAlarmService.EXTRA_IS_TEST, false)
        }
        val mainPendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_MAIN_FAJR,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleExactOrAlarmClock(triggerMillis, mainPendingIntent)

        // Schedule Pre-Alarm Reminder if enabled and still in the future
        if (settings.preAlarmMinutes > 0) {
            val preMillis = triggerMillis - settings.preAlarmMinutes * 60_000L
            if (preMillis > nowMillis + 5_000L) {
                val preIntent = Intent(context, PreAlarmReceiver::class.java).apply {
                    action = ACTION_TRIGGER_PRE_FAJR
                    putExtra(EXTRA_PRE_MINUTES, settings.preAlarmMinutes)
                    putExtra(FajrAlarmService.EXTRA_CITY_NAME, settings.cityName)
                    putExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT, fajrTimeText)
                }
                val prePendingIntent = PendingIntent.getBroadcast(
                    context,
                    REQ_PRE_FAJR,
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleExactAllowWhileIdle(preMillis, prePendingIntent)
            }
        }

        return triggerMillis
    }

    fun scheduleSnooze(
        minutes: Int,
        cityName: String,
        fajrTimeText: String,
        dateIso: String,
        fajrMillis: Long
    ) {
        val triggerMillis = System.currentTimeMillis() + minutes * 60_000L
        val snoozeIntent = Intent(context, FajrAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_FAJR
            putExtra(FajrAlarmService.EXTRA_CITY_NAME, cityName)
            putExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT, fajrTimeText)
            putExtra(FajrAlarmService.EXTRA_DATE_ISO, dateIso)
            putExtra(FajrAlarmService.EXTRA_FAJR_MILLIS, fajrMillis)
            putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, true)
            putExtra(FajrAlarmService.EXTRA_IS_TEST, false)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_SNOOZE_FAJR,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrAlarmClock(triggerMillis, pendingIntent)
    }

    fun cancelAll() {
        cancelMainAndPreAlarm()
        val snoozeIntent = Intent(context, FajrAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_FAJR
        }
        PendingIntent.getBroadcast(
            context,
            REQ_SNOOZE_FAJR,
            snoozeIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { alarmManager.cancel(it) }
    }

    private fun cancelMainAndPreAlarm() {
        val mainIntent = Intent(context, FajrAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_FAJR
        }
        PendingIntent.getBroadcast(
            context,
            REQ_MAIN_FAJR,
            mainIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { alarmManager.cancel(it) }

        val preIntent = Intent(context, PreAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_PRE_FAJR
        }
        PendingIntent.getBroadcast(
            context,
            REQ_PRE_FAJR,
            preIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { alarmManager.cancel(it) }
    }

    private fun scheduleExactOrAlarmClock(triggerMillis: Long, pendingIntent: PendingIntent) {
        val showIntent = PendingIntent.getActivity(
            context,
            REQ_SHOW_APP,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (canScheduleExactAlarms()) {
            runCatching {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerMillis, showIntent),
                    pendingIntent
                )
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    private fun scheduleExactAllowWhileIdle(triggerMillis: Long, pendingIntent: PendingIntent) {
        if (canScheduleExactAlarms()) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    companion object {
        const val ACTION_TRIGGER_FAJR = "com.example.action.TRIGGER_FAJR_ALARM"
        const val ACTION_TRIGGER_PRE_FAJR = "com.example.action.TRIGGER_PRE_FAJR"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"

        private const val REQ_MAIN_FAJR = 4001
        private const val REQ_PRE_FAJR = 4002
        private const val REQ_SNOOZE_FAJR = 4003
        private const val REQ_SHOW_APP = 4004
    }
}
