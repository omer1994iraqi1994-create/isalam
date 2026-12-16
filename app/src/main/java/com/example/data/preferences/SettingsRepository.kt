package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityInfo
import com.example.domain.model.FajrSettings
import com.example.domain.model.MuezzinVoice
import com.example.domain.model.SupportedCities
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.fajrDataStore: DataStore<Preferences> by preferencesDataStore(name = "fajr_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ALARM_ENABLED = booleanPreferencesKey("alarm_enabled")
        val REPEAT_DAILY = booleanPreferencesKey("repeat_daily")
        val PRE_ALARM_MINUTES = intPreferencesKey("pre_alarm_minutes")
        val VOLUME_PERCENT = intPreferencesKey("volume_percent")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SELECTED_VOICE = stringPreferencesKey("selected_voice")
        val CUSTOM_AUDIO_URI = stringPreferencesKey("custom_audio_uri")
        val CUSTOM_AUDIO_NAME = stringPreferencesKey("custom_audio_name")
        val CITY_NAME = stringPreferencesKey("city_name")
        val REGION_NAME = stringPreferencesKey("region_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val FAJR_MINUTE_OFFSET = intPreferencesKey("fajr_minute_offset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_TRIGGERED_DATE = stringPreferencesKey("last_triggered_date")
    }

    val settingsFlow: Flow<FajrSettings> = context.fajrDataStore.data.map { prefs ->
        val def = SupportedCities.defaultCity
        FajrSettings(
            alarmEnabled = prefs[Keys.ALARM_ENABLED] ?: true,
            repeatDaily = prefs[Keys.REPEAT_DAILY] ?: true,
            preAlarmMinutes = prefs[Keys.PRE_ALARM_MINUTES] ?: 10,
            volumePercent = prefs[Keys.VOLUME_PERCENT] ?: 85,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            selectedVoice = MuezzinVoice.fromId(prefs[Keys.SELECTED_VOICE]),
            customAudioUri = prefs[Keys.CUSTOM_AUDIO_URI],
            customAudioName = prefs[Keys.CUSTOM_AUDIO_NAME],
            cityName = prefs[Keys.CITY_NAME] ?: def.nameAr,
            regionName = prefs[Keys.REGION_NAME] ?: def.regionAr,
            countryName = prefs[Keys.COUNTRY_NAME] ?: def.countryAr,
            latitude = prefs[Keys.LATITUDE] ?: def.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: def.longitude,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: def.timeZoneId,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALCULATION_METHOD]),
            fajrMinuteOffset = prefs[Keys.FAJR_MINUTE_OFFSET] ?: 0,
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE]),
            lastTriggeredDateIso = prefs[Keys.LAST_TRIGGERED_DATE] ?: ""
        )
    }

    suspend fun getCurrentSettings(): FajrSettings = settingsFlow.first()

    suspend fun setAlarmEnabled(enabled: Boolean) {
        context.fajrDataStore.edit { it[Keys.ALARM_ENABLED] = enabled }
    }

    suspend fun setRepeatDaily(repeat: Boolean) {
        context.fajrDataStore.edit { it[Keys.REPEAT_DAILY] = repeat }
    }

    suspend fun setPreAlarmMinutes(minutes: Int) {
        context.fajrDataStore.edit { it[Keys.PRE_ALARM_MINUTES] = minutes }
    }

    suspend fun setVolumePercent(percent: Int) {
        context.fajrDataStore.edit { it[Keys.VOLUME_PERCENT] = percent.coerceIn(10, 100) }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.fajrDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setSelectedVoice(voice: MuezzinVoice) {
        context.fajrDataStore.edit { it[Keys.SELECTED_VOICE] = voice.id }
    }

    suspend fun setCustomAudio(uri: String, displayName: String) {
        context.fajrDataStore.edit {
            it[Keys.CUSTOM_AUDIO_URI] = uri
            it[Keys.CUSTOM_AUDIO_NAME] = displayName
            it[Keys.SELECTED_VOICE] = MuezzinVoice.CUSTOM.id
        }
    }

    suspend fun setCity(city: CityInfo) {
        context.fajrDataStore.edit {
            it[Keys.CITY_NAME] = city.nameAr
            it[Keys.REGION_NAME] = city.regionAr
            it[Keys.COUNTRY_NAME] = city.countryAr
            it[Keys.LATITUDE] = city.latitude
            it[Keys.LONGITUDE] = city.longitude
            it[Keys.TIMEZONE_ID] = city.timeZoneId
        }
    }

    suspend fun setCoordinates(
        cityName: String,
        regionName: String,
        countryName: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ) {
        context.fajrDataStore.edit {
            it[Keys.CITY_NAME] = cityName
            it[Keys.REGION_NAME] = regionName
            it[Keys.COUNTRY_NAME] = countryName
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
            it[Keys.TIMEZONE_ID] = timeZoneId
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.fajrDataStore.edit { it[Keys.CALCULATION_METHOD] = method.id }
    }

    suspend fun setFajrMinuteOffset(offset: Int) {
        context.fajrDataStore.edit { it[Keys.FAJR_MINUTE_OFFSET] = offset.coerceIn(-30, 30) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.fajrDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun markTriggeredToday(dateIso: String) {
        context.fajrDataStore.edit { it[Keys.LAST_TRIGGERED_DATE] = dateIso }
    }
}
