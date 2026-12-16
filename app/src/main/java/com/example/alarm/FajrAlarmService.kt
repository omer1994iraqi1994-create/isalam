package com.example.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.FajrLogRepository
import com.example.data.local.FajrWakeStatus
import com.example.data.preferences.SettingsRepository
import com.example.domain.model.FajrSettings
import com.example.domain.model.MuezzinVoice
import com.example.ui.wakeup.WakeUpActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ActiveAlarmUiState(
    val isRinging: Boolean = false,
    val cityName: String = "",
    val fajrTimeText: String = "",
    val dateIso: String = "",
    val fajrMillis: Long = 0L,
    val isTest: Boolean = false,
    val isSnooze: Boolean = false
)

object AlarmPlaybackState {
    private val _state = MutableStateFlow(ActiveAlarmUiState())
    val state: StateFlow<ActiveAlarmUiState> = _state.asStateFlow()

    fun update(newState: ActiveAlarmUiState) {
        _state.value = newState
    }
}

class FajrAlarmService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private var currentCityName: String = ""
    private var currentFajrTimeText: String = ""
    private var currentDateIso: String = LocalDate.now().toString()
    private var currentFajrMillis: Long = System.currentTimeMillis()
    private var currentIsTest: Boolean = false
    private var currentIsSnooze: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALARM -> {
                val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, currentIsTest)
                val isSnooze = intent.getBooleanExtra(EXTRA_IS_SNOOZE, currentIsSnooze)
                stopAlarmAndRecord(isTest = isTest, isSnooze = isSnooze)
                return START_NOT_STICKY
            }

            ACTION_SNOOZE_ALARM -> {
                snoozeFiveMinutes()
                return START_NOT_STICKY
            }

            else -> {
                currentCityName = intent?.getStringExtra(EXTRA_CITY_NAME).orEmpty()
                currentFajrTimeText = intent?.getStringExtra(EXTRA_FAJR_TIME_TEXT).orEmpty()
                currentDateIso = intent?.getStringExtra(EXTRA_DATE_ISO).orEmpty()
                    .ifBlank { LocalDate.now().toString() }
                currentFajrMillis = intent?.getLongExtra(EXTRA_FAJR_MILLIS, System.currentTimeMillis())
                    ?: System.currentTimeMillis()
                currentIsTest = intent?.getBooleanExtra(EXTRA_IS_TEST, false) ?: false
                currentIsSnooze = intent?.getBooleanExtra(EXTRA_IS_SNOOZE, false) ?: false

                val notification = NotificationHelper.buildAlarmNotification(
                    context = this,
                    cityName = currentCityName,
                    fajrTimeText = currentFajrTimeText,
                    isTest = currentIsTest,
                    isSnooze = currentIsSnooze
                )
                startForeground(NotificationHelper.ALARM_NOTIFICATION_ID, notification)
                acquireWakeLock()

                AlarmPlaybackState.update(
                    ActiveAlarmUiState(
                        isRinging = true,
                        cityName = currentCityName,
                        fajrTimeText = currentFajrTimeText,
                        dateIso = currentDateIso,
                        fajrMillis = currentFajrMillis,
                        isTest = currentIsTest,
                        isSnooze = currentIsSnooze
                    )
                )

                launchWakeUpScreen()
                serviceScope.launch {
                    val settings = SettingsRepository(applicationContext).getCurrentSettings()
                    if (currentCityName.isBlank()) currentCityName = settings.cityName
                    startAdhanPlayback(settings)
                    if (settings.vibrationEnabled) startVibration()
                }
            }
        }
        return START_STICKY
    }

    private fun launchWakeUpScreen() {
        val wakeIntent = Intent(this, WakeUpActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_CITY_NAME, currentCityName)
            putExtra(EXTRA_FAJR_TIME_TEXT, currentFajrTimeText)
            putExtra(EXTRA_DATE_ISO, currentDateIso)
            putExtra(EXTRA_FAJR_MILLIS, currentFajrMillis)
            putExtra(EXTRA_IS_TEST, currentIsTest)
            putExtra(EXTRA_IS_SNOOZE, currentIsSnooze)
        }
        runCatching { startActivity(wakeIntent) }
    }

    private fun startAdhanPlayback(settings: FajrSettings) {
        stopPlaybackOnly()
        requestAlarmAudioFocus()

        val volumeScalar = (settings.volumePercent.coerceIn(10, 100) / 100f)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val player = MediaPlayer().apply {
            setAudioAttributes(attrs)
            isLooping = true
            setVolume(volumeScalar, volumeScalar)
        }

        val loaded = runCatching {
            val customUriStr = settings.customAudioUri
            if (settings.selectedVoice == MuezzinVoice.CUSTOM && !customUriStr.isNullOrBlank()) {
                player.setDataSource(applicationContext, Uri.parse(customUriStr))
            } else {
                val resId = settings.selectedVoice.rawResId ?: R.raw.adhan_mosul
                val afd = resources.openRawResourceFd(resId)
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            }
            player.prepare()
            true
        }.getOrElse { false }

        if (!loaded) {
            runCatching {
                player.reset()
                player.setAudioAttributes(attrs)
                player.isLooping = true
                player.setVolume(volumeScalar, volumeScalar)
                val afd = resources.openRawResourceFd(R.raw.adhan_mosul)
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                player.prepare()
            }
        }

        runCatching {
            player.start()
            mediaPlayer = player
        }.onFailure {
            player.release()
        }
    }

    private fun stopAlarmAndRecord(isTest: Boolean, isSnooze: Boolean) {
        stopPlaybackOnly()
        stopVibration()
        releaseWakeLock()
        AlarmPlaybackState.update(ActiveAlarmUiState(isRinging = false))

        serviceScope.launch {
            if (!isTest) {
                val repo = FajrLogRepository(AppDatabase.getInstance(applicationContext).fajrLogDao())
                val status = if (isSnooze) FajrWakeStatus.SNOOZED else FajrWakeStatus.PRAYED
                repo.recordWakeUp(
                    dateIso = currentDateIso.ifBlank { LocalDate.now().toString() },
                    status = status,
                    wokeUpMillis = System.currentTimeMillis(),
                    fajrTimeMillis = currentFajrMillis,
                    cityName = currentCityName.ifBlank { "الموصل" }
                )
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun snoozeFiveMinutes() {
        stopPlaybackOnly()
        stopVibration()
        releaseWakeLock()
        AlarmPlaybackState.update(ActiveAlarmUiState(isRinging = false))

        FajrAlarmScheduler(applicationContext).scheduleSnooze(
            minutes = 5,
            cityName = currentCityName,
            fajrTimeText = currentFajrTimeText,
            dateIso = currentDateIso,
            fajrMillis = currentFajrMillis
        )
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun requestAlarmAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .build()
            audioFocusRequest = req
            am.requestAudioFocus(req)
        }
    }

    private fun abandonAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        }
    }

    private fun startVibration() {
        val pattern = longArrayOf(0, 600, 900, 600, 1200)
        val vibrator = getVibrator() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, 0)
        }
    }

    private fun stopVibration() {
        runCatching { getVibrator()?.cancel() }
    }

    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "IstaiqizFajr::AlarmWakeLock").apply {
            acquire(10 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
            wakeLock = null
        }
    }

    private fun stopPlaybackOnly() {
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
        abandonAudioFocus()
    }

    override fun onDestroy() {
        stopPlaybackOnly()
        stopVibration()
        releaseWakeLock()
        AlarmPlaybackState.update(ActiveAlarmUiState(isRinging = false))
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ALARM = "com.example.action.START_FAJR_ALARM"
        const val ACTION_STOP_ALARM = "com.example.action.STOP_FAJR_ALARM"
        const val ACTION_SNOOZE_ALARM = "com.example.action.SNOOZE_FAJR_ALARM"

        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_FAJR_TIME_TEXT = "extra_fajr_time_text"
        const val EXTRA_DATE_ISO = "extra_date_iso"
        const val EXTRA_FAJR_MILLIS = "extra_fajr_millis"
        const val EXTRA_IS_TEST = "extra_is_test"
        const val EXTRA_IS_SNOOZE = "extra_is_snooze"
    }
}
