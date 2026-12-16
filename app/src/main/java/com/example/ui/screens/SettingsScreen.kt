package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityInfo
import com.example.domain.model.MuezzinVoice
import com.example.domain.model.ThemeMode
import com.example.location.LocationHelper
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.FajrGlassCard
import com.example.ui.theme.LocalFajrPalette
import com.example.ui.viewmodel.FajrUiState

@Composable
fun SettingsScreen(
    uiState: FajrUiState,
    onToggleAlarm: () -> Unit,
    onSetRepeatDaily: (Boolean) -> Unit,
    onSetPreAlarmMinutes: (Int) -> Unit,
    onSetVolumePercent: (Int) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onSelectVoice: (MuezzinVoice) -> Unit,
    onTogglePreviewVoice: (MuezzinVoice) -> Unit,
    onPickCustomAudio: (Uri) -> Unit,
    onSelectCity: (CityInfo) -> Unit,
    onDetectLocation: () -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onSetFajrMinuteOffset: (Int) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onTestWakeUp: () -> Unit,
    onPermissionsUpdated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalFajrPalette.current
    val settings = uiState.settings
    var showCityPicker by remember { mutableStateOf(false) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onPickCustomAudio(uri)
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionsUpdated()
        if (granted) onDetectLocation()
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onPermissionsUpdated()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "إعدادات منبه الفجر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.goldAccent
                )
            }

            // 1. Alarm & Pre-alarm & Vibration
            item {
                FajrGlassCard {
                    Text(
                        text = "المنبه والتنبيه المسبق",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(10.dp))

                    SettingSwitchRow(
                        title = "تفعيل منبه الفجر",
                        subtitle = "إيقاظ يومي تلقائي عند دخول وقت الفجر",
                        checked = settings.alarmEnabled,
                        onCheckedChange = { onToggleAlarm() },
                        tag = "settings_alarm_switch"
                    )

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

                    SettingSwitchRow(
                        title = "تكرار الأذان يومياً",
                        subtitle = "إعادة جدولة أذان اليوم التالي تلقائياً",
                        checked = settings.repeatDaily,
                        onCheckedChange = onSetRepeatDaily,
                        tag = "settings_repeat_switch"
                    )

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

                    SettingSwitchRow(
                        title = "الاهتزاز مع الأذان",
                        subtitle = "تفعيل اهتزاز الهاتف عند حلول وقت الفجر",
                        checked = settings.vibrationEnabled,
                        onCheckedChange = onSetVibrationEnabled,
                        tag = "settings_vibration_switch"
                    )

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "التنبيه المسبق قبل الأذان",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "بدون", 5 to "٥ د", 10 to "١٠ د", 15 to "١٥ د").forEach { (mins, label) ->
                            FilterChip(
                                selected = settings.preAlarmMinutes == mins,
                                onClick = { onSetPreAlarmMinutes(mins) },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldAccent,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // 2. Adhan Voice & Volume
            item {
                FajrGlassCard {
                    Text(
                        text = "صوت المؤذن ومستوى الصوت",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(10.dp))

                    MuezzinVoice.entries.forEach { voice ->
                        val selected = settings.selectedVoice == voice
                        val isPlayingThis = uiState.previewPlayingVoice == voice
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (voice == MuezzinVoice.CUSTOM && settings.customAudioUri.isNullOrBlank()) {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    } else {
                                        onSelectVoice(voice)
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    if (voice == MuezzinVoice.CUSTOM && settings.customAudioUri.isNullOrBlank()) {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    } else {
                                        onSelectVoice(voice)
                                    }
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = palette.goldAccent)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = voice.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = if (voice == MuezzinVoice.CUSTOM && !settings.customAudioName.isNullOrBlank())
                                        "الملف المحدد: ${settings.customAudioName}"
                                    else voice.subtitleAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (voice == MuezzinVoice.CUSTOM) {
                                IconButton(
                                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AudioFile,
                                        contentDescription = "اختيار ملف صوتي",
                                        tint = palette.goldAccent
                                    )
                                }
                            }
                            if (voice != MuezzinVoice.CUSTOM || !settings.customAudioUri.isNullOrBlank()) {
                                IconButton(
                                    onClick = { onTogglePreviewVoice(voice) }
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlayingThis) "إيقاف المعاينة" else "معاينة الصوت",
                                        tint = palette.goldAccent
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = palette.goldAccent)
                            Text("مستوى صوت الأذان", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${settings.volumePercent}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldAccent
                        )
                    }
                    Slider(
                        value = settings.volumePercent.toFloat(),
                        onValueChange = { onSetVolumePercent(it.toInt()) },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.goldAccent,
                            activeTrackColor = palette.goldAccent
                        )
                    )
                }
            }

            // 3. City & Calculation Method
            item {
                FajrGlassCard {
                    Text(
                        text = "الموقع وطريقة حساب الفجر",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.cityName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = listOf(settings.regionName, settings.countryName)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" — ")
                                    .ifBlank { "إحداثيات مخصصة" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = uiState.nextFajrTimeText,
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (LocationHelper.hasCoarseLocationPermission(context)) {
                                    onDetectLocation()
                                } else {
                                    locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            enabled = !uiState.locationDetecting,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_gps_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.goldAccent,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uiState.locationDetecting) "جارٍ التحديد..." else "تحديد تلقائي")
                        }

                        OutlinedButton(
                            onClick = { showCityPicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_manual_city_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.goldAccent)
                        ) {
                            Icon(
                                Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("اختيار المدينة", color = palette.goldAccent)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "طريقة حساب صلاة الفجر",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))

                    CalculationMethod.entries.forEach { method ->
                        val selected = settings.calculationMethod == method
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectMethod(method) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectMethod(method) },
                                colors = RadioButtonDefaults.colors(selectedColor = palette.goldAccent)
                            )
                            Column {
                                Text(
                                    text = method.titleAr,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = method.subtitleAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تعديل احتياطي لوقت الفجر", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "تقديم أو تأخير الأذان بالدقائق",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onSetFajrMinuteOffset(settings.fajrMinuteOffset - 1) }
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "إنقاص دقيقة", tint = palette.goldAccent)
                            }
                            Text(
                                text = if (settings.fajrMinuteOffset > 0) "+${settings.fajrMinuteOffset} د"
                                else "${settings.fajrMinuteOffset} د",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onSetFajrMinuteOffset(settings.fajrMinuteOffset + 1) }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "زيادة دقيقة", tint = palette.goldAccent)
                            }
                        }
                    }
                }
            }

            // 4. Theme, Permissions, Battery & Test Wake-Up
            item {
                val r = uiState.systemReadiness
                FajrGlassCard {
                    Text(
                        text = "المظهر والبطارية والتنبيهات",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(10.dp))

                    Text("مظهر التطبيق", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onSelectThemeMode(mode) },
                                label = { Text(mode.titleAr) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldAccent,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 12.dp))

                    PermissionStatusRow(
                        icon = Icons.Rounded.Schedule,
                        title = "صلاحية المنبهات الدقيقة",
                        isReady = r.canScheduleExactAlarms,
                        actionLabel = "تفعيل",
                        onActionClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    PermissionStatusRow(
                        icon = Icons.Rounded.Notifications,
                        title = "صلاحية الإشعارات والتنبيه الكامل",
                        isReady = r.hasNotificationPermission,
                        actionLabel = "السماح",
                        onActionClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    PermissionStatusRow(
                        icon = Icons.Rounded.BatteryChargingFull,
                        title = "استثناء تحسين البطارية (موصى به)",
                        isReady = r.isBatteryOptimizationIgnored,
                        actionLabel = "إعفاء",
                        onActionClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            runCatching { context.startActivity(intent) }.onFailure {
                                runCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                            }
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = onTestWakeUp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("settings_test_wakeup_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.goldAccent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تجربة شاشة الاستيقاظ والأذان الآن", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showCityPicker) {
        CityPickerSheet(
            selectedCityName = settings.cityName,
            isDetectingLocation = uiState.locationDetecting,
            onDetectLocation = {
                if (LocationHelper.hasCoarseLocationPermission(context)) {
                    onDetectLocation()
                } else {
                    locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            onSelectCity = onSelectCity,
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val palette = LocalFajrPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = palette.goldAccent
            )
        )
    }
}

@Composable
private fun PermissionStatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    isReady: Boolean,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    val palette = LocalFajrPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isReady) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (isReady) palette.success else palette.warning,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (isReady) {
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.success.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "مفعّل",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.success,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            OutlinedButton(
                onClick = onActionClick,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.warning)
            ) {
                Text(actionLabel, color = palette.warning)
            }
        }
    }
}
