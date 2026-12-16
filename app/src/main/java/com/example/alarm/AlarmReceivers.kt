package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.data.preferences.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class FajrAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(appContext)
                val settings = repo.getCurrentSettings()

                val isTest = intent.getBooleanExtra(FajrAlarmService.EXTRA_IS_TEST, false)
                val isSnooze = intent.getBooleanExtra(FajrAlarmService.EXTRA_IS_SNOOZE, false)
                val dateIso = intent.getStringExtra(FajrAlarmService.EXTRA_DATE_ISO)
                    ?.ifBlank { LocalDate.now().toString() }
                    ?: LocalDate.now().toString()

                // Prevent duplicate triggering on the same date for scheduled main alarms
                if (!isTest && !isSnooze && settings.lastTriggeredDateIso == dateIso) {
                    return@launch
                }

                if (!isTest && !isSnooze) {
                    repo.markTriggeredToday(dateIso)
                    val scheduler = FajrAlarmScheduler(appContext)
                    if (settings.repeatDaily) {
                        // Schedule tomorrow's Fajr alarm (offset +3 min from now ensures next day)
                        scheduler.scheduleFromSettings(settings, nowMillis = System.currentTimeMillis() + 180_000L)
                    } else {
                        repo.setAlarmEnabled(false)
                        scheduler.cancelAll()
                    }
                }

                val serviceIntent = Intent(appContext, FajrAlarmService::class.java).apply {
                    action = FajrAlarmService.ACTION_START_ALARM
                    putExtra(
                        FajrAlarmService.EXTRA_CITY_NAME,
                        intent.getStringExtra(FajrAlarmService.EXTRA_CITY_NAME) ?: settings.cityName
                    )
                    putExtra(
                        FajrAlarmService.EXTRA_FAJR_TIME_TEXT,
                        intent.getStringExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT) ?: ""
                    )
                    putExtra(FajrAlarmService.EXTRA_DATE_ISO, dateIso)
                    putExtra(
                        FajrAlarmService.EXTRA_FAJR_MILLIS,
                        intent.getLongExtra(FajrAlarmService.EXTRA_FAJR_MILLIS, System.currentTimeMillis())
                    )
                    putExtra(FajrAlarmService.EXTRA_IS_TEST, isTest)
                    putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, isSnooze)
                }
                ContextCompat.startForegroundService(appContext, serviceIntent)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class PreAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val minutes = intent.getIntExtra(FajrAlarmScheduler.EXTRA_PRE_MINUTES, 10)
        val city = intent.getStringExtra(FajrAlarmService.EXTRA_CITY_NAME) ?: ""
        val timeText = intent.getStringExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT) ?: ""
        NotificationHelper.showPreAlarmNotification(context, minutes, city, timeText)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )
        if (intent.action !in validActions) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsRepository(appContext).getCurrentSettings()
                FajrAlarmScheduler(appContext).scheduleFromSettings(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
