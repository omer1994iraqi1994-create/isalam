package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.CityInfo
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.FajrGlassCard
import com.example.ui.components.IslamicCrescentEmblem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalFajrPalette
import com.example.ui.viewmodel.FajrUiState

@Composable
fun HomeScreen(
    uiState: FajrUiState,
    onToggleAlarm: () -> Unit,
    onSelectCity: (CityInfo) -> Unit,
    onDetectLocation: () -> Unit,
    onTestWakeUp: () -> Unit,
    onFixPermissionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFajrPalette.current
    var showCityPicker by remember { mutableStateOf(false) }

    val alarmEnabled = uiState.settings.alarmEnabled
    val toggleContainerColor by animateColorAsState(
        targetValue = if (alarmEnabled) palette.goldAccent else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "alarmButtonBg"
    )
    val toggleContentColor by animateColorAsState(
        targetValue = if (alarmEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        label = "alarmButtonFg"
    )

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
            // Header Row: App Identity & City Chip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IslamicCrescentEmblem()
                        Column {
                            Text(
                                text = "استيقظ للفجر",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.goldAccent
                            )
                            Text(
                                text = uiState.settings.calculationMethod.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clickable { showCityPicker = true }
                            .testTag("home_city_chip"),
                        shape = RoundedCornerShape(50),
                        color = palette.cardGlass,
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "المدينة الحالية",
                                tint = palette.goldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.settings.cityName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Morning Calligraphic Banner + Live Clock + Hijri & Gregorian Dates
            item {
                FajrGlassCard(highlightBorder = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "حيّ على الصلاة، حيّ على الفلاح",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = palette.goldAccent,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.liveClockText,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiState.livePeriodText,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.goldAccent,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.goldSoft
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = uiState.hijriDateText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = uiState.gregorianDateText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Next Fajr Adhan + Countdown Ring + Alarm Status
            item {
                FajrGlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WbTwilight,
                                    contentDescription = null,
                                    tint = palette.goldAccent
                                )
                                Text(
                                    text = "أذان الفجر القادم",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (alarmEnabled) palette.success.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (alarmEnabled) palette.success else palette.cardBorder
                                )
                            ) {
                                Text(
                                    text = if (alarmEnabled) "المنبه مفعّل" else "المنبه متوقف",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (alarmEnabled) palette.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                        .testTag("alarm_status_badge")
                                )
                            }
                        }

                        // Circular countdown arc around Fajr Time + Remaining time
                        Box(
                            modifier = Modifier.size(196.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val trackColor = palette.cardBorder.copy(alpha = 0.45f)
                            val activeColor = if (alarmEnabled) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 10.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = activeColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * uiState.countdownProgress,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = uiState.nextFajrTimeText,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "متبقي للأذان",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.countdownText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Metadata Pills: Sunrise, Pre-Alarm, Daily Repeat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoMiniChip(
                                label = "الشروق: ${uiState.todaySunriseText}",
                                modifier = Modifier.weight(1f)
                            )
                            InfoMiniChip(
                                label = if (uiState.settings.preAlarmMinutes > 0)
                                    "تنبيه مسبق: ${uiState.settings.preAlarmMinutes} د"
                                else "بدون تنبيه مسبق",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.settings.repeatDaily)
                                    "يعمل تلقائياً كل يوم — ${uiState.settings.selectedVoice.titleAr}"
                                else
                                    "منبه لمرة واحدة — ${uiState.settings.selectedVoice.titleAr}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Large Primary Toggle Button
            item {
                Button(
                    onClick = onToggleAlarm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("toggle_fajr_alarm_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = toggleContainerColor,
                        contentColor = toggleContentColor
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        imageVector = if (alarmEnabled) Icons.Rounded.Alarm else Icons.Rounded.AlarmOff,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (alarmEnabled) "إيقاف منبه الفجر" else "تفعيل منبه الفجر",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // System Readiness Warning if Permissions / Exact Alarm / Battery Optimization need attention
            item {
                val r = uiState.systemReadiness
                val needsAttention = !r.hasNotificationPermission || !r.canScheduleExactAlarms || !r.isBatteryOptimizationIgnored
                AnimatedVisibility(visible = needsAttention) {
                    FajrGlassCard(highlightBorder = false) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(palette.warning.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryAlert,
                                    contentDescription = null,
                                    tint = palette.warning
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "لضمان عدم ضياع أذان الفجر",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.warning
                                )
                                Text(
                                    text = buildString {
                                        if (!r.canScheduleExactAlarms) append("• يرجى السماح بالمنبهات الدقيقة\n")
                                        if (!r.hasNotificationPermission) append("• يرجى تفعيل صلاحية الإشعارات\n")
                                        if (!r.isBatteryOptimizationIgnored) append("• استثناء التطبيق من تحسين البطارية")
                                    }.trimEnd(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onFixPermissionsClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_permissions_settings_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.warning)
                        ) {
                            Text("ضبط الصلاحيات والبطارية", color = palette.warning)
                        }
                    }
                }
            }

            // Daily Motivational Card + Quick Test Wake-up Screen
            item {
                FajrGlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = palette.goldAccent
                        )
                        Text(
                            text = "رسالة الفجر اليومية",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = uiState.dailyMotivation,
                        fontFamily = AmiriFontFamily,
                        fontSize = 19.sp,
                        lineHeight = 29.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onTestWakeUp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_test_wakeup_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = palette.goldAccent
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "تجربة شاشة الاستيقاظ والأذان",
                            color = palette.goldAccent
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showCityPicker) {
        CityPickerSheet(
            selectedCityName = uiState.settings.cityName,
            isDetectingLocation = uiState.locationDetecting,
            onDetectLocation = onDetectLocation,
            onSelectCity = onSelectCity,
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
private fun InfoMiniChip(label: String, modifier: Modifier = Modifier) {
    val palette = LocalFajrPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.6f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}
