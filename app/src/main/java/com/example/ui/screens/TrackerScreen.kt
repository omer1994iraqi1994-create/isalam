package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.FajrWakeStatus
import com.example.domain.prayer.ArabicDateFormatter
import com.example.ui.components.FajrGlassCard
import com.example.ui.theme.LocalFajrPalette
import com.example.ui.viewmodel.FajrUiState
import java.time.LocalDate

@Composable
fun TrackerScreen(
    uiState: FajrUiState,
    onLogDate: (LocalDate, FajrWakeStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFajrPalette.current
    val stats = uiState.stats
    val today = LocalDate.now()
    val todayLog = stats.logsByDate[today.toString()]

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
                    text = "متابعة الالتزام بصلاة الفجر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.goldAccent
                )
            }

            // Streak Hero Summary
            item {
                FajrGlassCard(highlightBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StreakStatItem(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${stats.currentStreak}",
                            label = "الالتزام الحالي (يوم)",
                            tint = palette.goldAccent
                        )
                        StreakStatItem(
                            icon = Icons.Rounded.EmojiEvents,
                            value = "${stats.bestStreak}",
                            label = "أفضل سلسلة",
                            tint = palette.success
                        )
                        StreakStatItem(
                            icon = Icons.Rounded.CheckCircle,
                            value = "${stats.totalPrayedDays}",
                            label = "إجمالي الأيام",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Today's Quick Check-In Card
            item {
                FajrGlassCard {
                    Text(
                        text = "تسجيل فجر اليوم",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when (todayLog?.status) {
                            FajrWakeStatus.PRAYED.code -> "تم تسجيل استيقاظك وصلاتك للفجر اليوم بحمد الله."
                            FajrWakeStatus.SNOOZED.code -> "تم تسجيل استيقاظك اليوم بعد غفوة، تقبل الله طاعتك."
                            FajrWakeStatus.MISSED.code -> "تم تسجيل اليوم كفائتة؛ جدد النية لغدٍ بإذن الله."
                            else -> "لم يُسجل فجر اليوم بعد — سجل استيقاظك أو يتم التسجيل تلقائياً عند إيقاف الأذان."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onLogDate(today, FajrWakeStatus.PRAYED) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("log_today_prayed_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.success,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("صليت الفجر")
                        }
                        OutlinedButton(
                            onClick = { onLogDate(today, FajrWakeStatus.SNOOZED) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("log_today_snoozed_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.goldAccent)
                        ) {
                            Icon(
                                Icons.Rounded.Snooze,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("بعد غفوة", color = palette.goldAccent)
                        }
                    }
                }
            }

            // Weekly & Monthly Stats Rings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatRingCard(
                        title = "إحصائية الأسبوع",
                        subtitle = "${stats.weeklyPrayedCount} من ٧ أيام",
                        percent = stats.weeklyRatePercent,
                        ringColor = palette.goldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatRingCard(
                        title = "إحصائية الشهر",
                        subtitle = "${stats.monthlyPrayedCount} من ٣٠ يوماً",
                        percent = stats.monthlyRatePercent,
                        ringColor = palette.success,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7-Day Recent History Bar
            item {
                FajrGlassCard {
                    Text(
                        text = "أيام الأسبوع الأخير",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (offset in 6 downTo 0) {
                            val d = today.minusDays(offset.toLong())
                            val log = stats.logsByDate[d.toString()]
                            val dayName = ArabicDateFormatter.weekdayNameAr(d.dayOfWeek).take(2)
                            val dotColor = when (log?.status) {
                                FajrWakeStatus.PRAYED.code -> palette.success
                                FajrWakeStatus.SNOOZED.code -> palette.goldAccent
                                FajrWakeStatus.MISSED.code -> palette.danger
                                else -> palette.cardBorder.copy(alpha = 0.5f)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(dotColor.copy(alpha = if (log != null) 0.25f else 0.15f))
                                        .clickable {
                                            val nextStatus = when (log?.status) {
                                                FajrWakeStatus.PRAYED.code -> FajrWakeStatus.SNOOZED
                                                FajrWakeStatus.SNOOZED.code -> FajrWakeStatus.MISSED
                                                else -> FajrWakeStatus.PRAYED
                                            }
                                            onLogDate(d, nextStatus)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${d.dayOfMonth}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (log != null) dotColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 30-Day Monthly Log Grid
            item {
                FajrGlassCard {
                    Text(
                        text = "سجل الاستيقاظ الشهري (٣٠ يوماً)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "اضغط على أي يوم لتحديث حالته",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    val daysList = (29 downTo 0).map { today.minusDays(it.toLong()) }
                    val rows = daysList.chunked(6)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { weekRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                weekRow.forEach { d ->
                                    val log = stats.logsByDate[d.toString()]
                                    val bg = when (log?.status) {
                                        FajrWakeStatus.PRAYED.code -> palette.success.copy(alpha = 0.22f)
                                        FajrWakeStatus.SNOOZED.code -> palette.goldAccent.copy(alpha = 0.22f)
                                        FajrWakeStatus.MISSED.code -> palette.danger.copy(alpha = 0.22f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    }
                                    val border = when (log?.status) {
                                        FajrWakeStatus.PRAYED.code -> palette.success
                                        FajrWakeStatus.SNOOZED.code -> palette.goldAccent
                                        FajrWakeStatus.MISSED.code -> palette.danger
                                        else -> palette.cardBorder.copy(alpha = 0.45f)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable {
                                                val nextStatus = when (log?.status) {
                                                    FajrWakeStatus.PRAYED.code -> FajrWakeStatus.SNOOZED
                                                    FajrWakeStatus.SNOOZED.code -> FajrWakeStatus.MISSED
                                                    else -> FajrWakeStatus.PRAYED
                                                }
                                                onLogDate(d, nextStatus)
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = bg,
                                        border = BorderStroke(1.dp, border)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${d.dayOfMonth}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot(color = palette.success, label = "في وقتها")
                        LegendDot(color = palette.goldAccent, label = "بعد غفوة")
                        LegendDot(color = palette.danger, label = "فاتت")
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun StreakStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = tint
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatRingCard(
    title: String,
    subtitle: String,
    percent: Int,
    ringColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalFajrPalette.current
    FajrGlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                val track = palette.cardBorder.copy(alpha = 0.4f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 8.dp.toPx()
                    drawArc(
                        color = track,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = (percent / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ringColor
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
