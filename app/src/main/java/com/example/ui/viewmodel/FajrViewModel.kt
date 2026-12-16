package com.example.ui.viewmodel

import android.Manifest
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AdhanPreviewPlayer
import com.example.alarm.FajrAlarmReceiver
import com.example.alarm.FajrAlarmScheduler
import com.example.alarm.FajrAlarmService
import com.example.data.local.AppDatabase
import com.example.data.local.FajrLogRepository
import com.example.data.local.FajrStats
import com.example.data.local.FajrWakeStatus
import com.example.data.preferences.SettingsRepository
import com.example.domain.model.AdhkarRepository
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityInfo
import com.example.domain.model.FajrSettings
import com.example.domain.model.MuezzinVoice
import com.example.domain.model.ThemeMode
import com.example.domain.prayer.ArabicDateFormatter
import com.example.domain.prayer.FajrCalculator
import com.example.location.LocationDetectResult
import com.example.location.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class SystemReadiness(
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val isBatteryOptimizationIgnored: Boolean = false,
    val hasLocationPermission: Boolean = false
)

data class FajrUiState(
    val settings: FajrSettings = FajrSettings(),
    val stats: FajrStats = FajrStats(),
    val nowMillis: Long = System.currentTimeMillis(),
    val liveClockText: String = "--:--:--",
    val livePeriodText: String = "صباحاً",
    val hijriDateText: String = "",
    val gregorianDateText: String = "",
    val nextFajrTimeText: String = "--:--",
    val todaySunriseText: String = "--:--",
    val countdownText: String = "00:00:00",
    val countdownProgress: Float = 0f,
    val nextFajrMillis: Long = 0L,
    val dailyMotivation: String = "",
    val previewPlayingVoice: MuezzinVoice? = null,
    val systemReadiness: SystemReadiness = SystemReadiness(),
    val locationDetecting: Boolean = false,
    val statusBannerMessage: String? = null
)

class FajrViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsRepo = SettingsRepository(appContext)
    private val logRepo = FajrLogRepository(AppDatabase.getInstance(appContext).fajrLogDao())
    private val scheduler = FajrAlarmScheduler(appContext)
    private val previewPlayer = AdhanPreviewPlayer(appContext)

    private val readinessFlow = MutableStateFlow(readSystemReadiness())
    private val locationDetectingFlow = MutableStateFlow(false)
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    private data class ExtraUiFlags(
        val previewVoice: MuezzinVoice?,
        val readiness: SystemReadiness,
        val locationDetecting: Boolean,
        val statusMsg: String?
    )

    private val extraFlagsFlow = combine(
        previewPlayer.playingVoice,
        readinessFlow,
        locationDetectingFlow,
        statusMessageFlow
    ) { voice, readiness, detecting, msg ->
        ExtraUiFlags(voice, readiness, detecting, msg)
    }

    val uiState: StateFlow<FajrUiState> = combine(
        settingsRepo.settingsFlow,
        logRepo.observeStats(),
        tickerFlow,
        extraFlagsFlow
    ) { settings, stats, nowMillis, extra ->
        val snapshot = FajrCalculator.calculateScheduleSnapshot(
            nowMillis = nowMillis,
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneId = settings.timeZoneId,
            method = settings.calculationMethod,
            minuteOffset = settings.fajrMinuteOffset
        )
        val zone = runCatching { ZoneId.of(settings.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
        val zonedNow = Instant.ofEpochMilli(nowMillis).atZone(zone)
        val diffMillis = (snapshot.nextFajrMillis - nowMillis).coerceAtLeast(0L)
        val dayWindow = 24f * 3600f * 1000f
        val progress = (1f - (diffMillis.toFloat() / dayWindow)).coerceIn(0.05f, 1f)

        FajrUiState(
            settings = settings,
            stats = stats,
            nowMillis = nowMillis,
            liveClockText = ArabicDateFormatter.formatClockWithSeconds(nowMillis, settings.timeZoneId),
            livePeriodText = ArabicDateFormatter.formatPeriodAr(nowMillis, settings.timeZoneId),
            hijriDateText = ArabicDateFormatter.formatHijriDate(nowMillis, settings.timeZoneId),
            gregorianDateText = ArabicDateFormatter.formatGregorianDate(zonedNow),
            nextFajrTimeText = ArabicDateFormatter.formatTime12Ar(snapshot.nextFajrTimes.fajrZoned),
            todaySunriseText = ArabicDateFormatter.formatTime12Ar(snapshot.todayTimes.sunriseZoned),
            countdownText = ArabicDateFormatter.formatCountdown(diffMillis),
            countdownProgress = progress,
            nextFajrMillis = snapshot.nextFajrMillis,
            dailyMotivation = AdhkarRepository.motivationForDay(zonedNow.toLocalDate().toEpochDay()),
            previewPlayingVoice = extra.previewVoice,
            systemReadiness = extra.readiness,
            locationDetecting = extra.locationDetecting,
            statusBannerMessage = extra.statusMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FajrUiState()
    )

    init {
        viewModelScope.launch {
            val current = settingsRepo.getCurrentSettings()
            if (current.alarmEnabled) {
                scheduler.scheduleFromSettings(current)
            }
        }
    }

    fun refreshSystemReadiness() {
        readinessFlow.value = readSystemReadiness()
    }

    private fun readSystemReadiness(): SystemReadiness {
        val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val pm = appContext.getSystemService(PowerManager::class.java)
        val batteryIgnored = pm?.isIgnoringBatteryOptimizations(appContext.packageName) ?: true
        return SystemReadiness(
            hasNotificationPermission = hasNotif,
            canScheduleExactAlarms = scheduler.canScheduleExactAlarms(),
            isBatteryOptimizationIgnored = batteryIgnored,
            hasLocationPermission = LocationHelper.hasCoarseLocationPermission(appContext)
        )
    }

    fun toggleAlarm() {
        viewModelScope.launch {
            val current = settingsRepo.getCurrentSettings()
            val nextEnabled = !current.alarmEnabled
            settingsRepo.setAlarmEnabled(nextEnabled)
            val updated = current.copy(alarmEnabled = nextEnabled)
            if (nextEnabled) {
                scheduler.scheduleFromSettings(updated)
                statusMessageFlow.value = "تم تفعيل منبه الفجر التلقائي بنجاح"
            } else {
                scheduler.cancelAll()
                statusMessageFlow.value = "تم إيقاف منبه الفجر مؤقتاً"
            }
        }
    }

    fun setRepeatDaily(repeat: Boolean) {
        viewModelScope.launch {
            settingsRepo.setRepeatDaily(repeat)
            rescheduleLatest()
        }
    }

    fun setPreAlarmMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepo.setPreAlarmMinutes(minutes)
            rescheduleLatest()
        }
    }

    fun setVolumePercent(percent: Int) {
        viewModelScope.launch {
            settingsRepo.setVolumePercent(percent)
            previewPlayer.updateVolume(percent)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setVibrationEnabled(enabled)
        }
    }

    fun selectVoice(voice: MuezzinVoice) {
        viewModelScope.launch {
            settingsRepo.setSelectedVoice(voice)
        }
    }

    fun togglePreviewVoice(voice: MuezzinVoice) {
        val s = uiState.value.settings
        previewPlayer.togglePreview(voice, s.customAudioUri, s.volumePercent)
    }

    fun stopPreview() {
        previewPlayer.stop()
    }

    fun onCustomAudioPicked(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = resolveFileName(uri) ?: "ملف أذان مخصص"
            settingsRepo.setCustomAudio(uri.toString(), displayName)
            statusMessageFlow.value = "تم اختيار الصوت: $displayName"
        }
    }

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }

    fun selectCity(city: CityInfo) {
        viewModelScope.launch {
            settingsRepo.setCity(city)
            rescheduleLatest()
            statusMessageFlow.value = "تم تحديث المدينة إلى ${city.nameAr}"
        }
    }

    fun detectLocationNow() {
        viewModelScope.launch {
            locationDetectingFlow.value = true
            refreshSystemReadiness()
            when (val result = LocationHelper.detectCurrentLocation(appContext)) {
                is LocationDetectResult.Success -> {
                    settingsRepo.setCoordinates(
                        cityName = result.cityName,
                        regionName = result.regionName,
                        countryName = result.countryName,
                        latitude = result.latitude,
                        longitude = result.longitude,
                        timeZoneId = result.timeZoneId
                    )
                    rescheduleLatest()
                    statusMessageFlow.value = "تم تحديد الموقع: ${result.cityName}"
                }

                is LocationDetectResult.Error -> {
                    statusMessageFlow.value = result.messageAr
                }
            }
            locationDetectingFlow.value = false
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            settingsRepo.setCalculationMethod(method)
            rescheduleLatest()
        }
    }

    fun setFajrMinuteOffset(offset: Int) {
        viewModelScope.launch {
            settingsRepo.setFajrMinuteOffset(offset)
            rescheduleLatest()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepo.setThemeMode(mode)
        }
    }

    fun logFajrStatus(date: LocalDate, status: FajrWakeStatus) {
        viewModelScope.launch {
            val s = uiState.value.settings
            val dayTimes = FajrCalculator.calculateDayTimes(
                date = date,
                latitude = s.latitude,
                longitude = s.longitude,
                timeZoneId = s.timeZoneId,
                method = s.calculationMethod,
                minuteOffset = s.fajrMinuteOffset
            )
            logRepo.recordWakeUp(
                dateIso = date.toString(),
                status = status,
                wokeUpMillis = System.currentTimeMillis(),
                fajrTimeMillis = dayTimes.fajrZoned.toInstant().toEpochMilli(),
                cityName = s.cityName
            )
            statusMessageFlow.value = "تم تسجيل حالة يوم ${date}: ${status.labelAr}"
        }
    }

    fun triggerTestWakeUp() {
        previewPlayer.stop()
        val state = uiState.value
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmScheduler.ACTION_TRIGGER_FAJR
            putExtra(FajrAlarmService.EXTRA_CITY_NAME, state.settings.cityName)
            putExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT, state.nextFajrTimeText)
            putExtra(FajrAlarmService.EXTRA_DATE_ISO, LocalDate.now().toString())
            putExtra(FajrAlarmService.EXTRA_FAJR_MILLIS, state.nextFajrMillis)
            putExtra(FajrAlarmService.EXTRA_IS_TEST, true)
            putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, false)
        }
        appContext.sendBroadcast(intent)
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    private suspend fun rescheduleLatest() {
        val latest = settingsRepo.getCurrentSettings()
        if (latest.alarmEnabled) {
            scheduler.scheduleFromSettings(latest)
        } else {
            scheduler.cancelAll()
        }
    }

    override fun onCleared() {
        previewPlayer.stop()
        super.onCleared()
    }
}
