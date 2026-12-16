package com.example.ui.wakeup

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alarm.AlarmPlaybackState
import com.example.alarm.FajrAlarmService
import com.example.domain.model.ThemeMode
import com.example.ui.components.DawnSkyScaffoldBackground
import com.example.ui.components.FajrGlassCard
import com.example.ui.components.IslamicCrescentEmblem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IstaiqizFajrTheme
import com.example.ui.theme.LocalFajrPalette

class WakeUpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenDisplay()
        enableEdgeToEdge()

        val initialCity = intent.getStringExtra(FajrAlarmService.EXTRA_CITY_NAME).orEmpty()
        val initialTime = intent.getStringExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT).orEmpty()
        val isTest = intent.getBooleanExtra(FajrAlarmService.EXTRA_IS_TEST, false)
        val isSnooze = intent.getBooleanExtra(FajrAlarmService.EXTRA_IS_SNOOZE, false)

        setContent {
            val activeState by AlarmPlaybackState.state.collectAsStateWithLifecycle()

            LaunchedEffect(activeState.isRinging) {
                // If stopped via notification button while activity is visible, close cleanly
                if (!activeState.isRinging && intent != null && !isFinishing) {
                    // Only auto-close after initial start if it had been ringing; handled cleanly via user actions
                }
            }

            IstaiqizFajrTheme(themeMode = ThemeMode.DARK) {
                // Keep WakeUp screen visible until user taps Stop or Snooze
                BackHandler(enabled = true) {}

                WakeUpScreen(
                    cityName = activeState.cityName.ifBlank { initialCity }.ifBlank { "الموصل" },
                    fajrTimeText = activeState.fajrTimeText.ifBlank { initialTime },
                    isTest = activeState.isTest || isTest,
                    onStopAlarm = {
                        val stopIntent = Intent(this, FajrAlarmService::class.java).apply {
                            action = FajrAlarmService.ACTION_STOP_ALARM
                            putExtra(FajrAlarmService.EXTRA_IS_TEST, activeState.isTest || isTest)
                            putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, activeState.isSnooze || isSnooze)
                        }
                        startService(stopIntent)
                        finish()
                    },
                    onSnooze = {
                        val snoozeIntent = Intent(this, FajrAlarmService::class.java).apply {
                            action = FajrAlarmService.ACTION_SNOOZE_ALARM
                        }
                        startService(snoozeIntent)
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockScreenDisplay() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(KeyguardManager::class.java)
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }
}

@Composable
fun WakeUpScreen(
    cityName: String,
    fajrTimeText: String,
    isTest: Boolean,
    onStopAlarm: () -> Unit,
    onSnooze: () -> Unit
) {
    val palette = LocalFajrPalette.current
    val pulseTransition = rememberInfiniteTransition(label = "wakePulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    DawnSkyScaffoldBackground(showDawnArtwork = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (isTest) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.goldSoft,
                        border = BorderStroke(1.dp, palette.goldAccent)
                    ) {
                        Text(
                            text = "معاينة تجريبية لشاشة الاستيقاظ",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.goldAccent,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // Pulsing Crescent Emblem
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .scale(pulseScale)
                        .background(palette.goldSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IslamicCrescentEmblem(modifier = Modifier.size(64.dp))
                }

                Text(
                    text = "حان الآن وقت صلاة الفجر",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 44.sp,
                    color = palette.goldAccent,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "الصلاة خير من النوم",
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                if (fajrTimeText.isNotBlank()) {
                    Text(
                        text = "$cityName — $fajrTimeText",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FajrGlassCard(highlightBorder = true) {
                    Text(
                        text = "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور",
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 30.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onStopAlarm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("wake_stop_alarm_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.goldAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.AlarmOff, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "إيقاف الأذان — استيقظت للصلاة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("wake_snooze_button"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, palette.goldAccent)
                ) {
                    Icon(Icons.Rounded.Snooze, contentDescription = null, tint = palette.goldAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "غفوة ٥ دقائق",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
