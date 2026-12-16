package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemeMode

@Immutable
data class FajrPalette(
    val isDark: Boolean,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val cardGlass: Color,
    val cardBorder: Color,
    val goldAccent: Color,
    val goldSoft: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val DarkFajrPalette = FajrPalette(
    isDark = true,
    skyTop = MidnightNavy,
    skyMid = DeepNavy,
    skyBottom = Color(0xFF1B2B4B),
    cardGlass = CardNavy.copy(alpha = 0.86f),
    cardBorder = BorderNavy.copy(alpha = 0.7f),
    goldAccent = DawnGold,
    goldSoft = SoftGoldTint,
    success = EmeraldSuccess,
    warning = AmberWarm,
    danger = CoralAlert
)

private val LightFajrPalette = FajrPalette(
    isDark = false,
    skyTop = Color(0xFFEDE6D4),
    skyMid = DawnPearlBg,
    skyBottom = Color(0xFFFDFBF7),
    cardGlass = DawnCreamSurface.copy(alpha = 0.94f),
    cardBorder = DawnBorder,
    goldAccent = AntiqueGold,
    goldSoft = Color(0x229F7414),
    success = EmeraldDeep,
    warning = Color(0xFFC2780A),
    danger = CoralDeep
)

val LocalFajrPalette = staticCompositionLocalOf { DarkFajrPalette }

private val DarkColorScheme = darkColorScheme(
    primary = DawnGold,
    onPrimary = MidnightNavy,
    primaryContainer = ElevatedNavy,
    onPrimaryContainer = BrightGold,
    secondary = BrightGold,
    onSecondary = MidnightNavy,
    secondaryContainer = CardNavy,
    onSecondaryContainer = IvoryText,
    background = MidnightNavy,
    onBackground = IvoryText,
    surface = DeepNavy,
    onSurface = IvoryText,
    surfaceVariant = CardNavy,
    onSurfaceVariant = MistText,
    outline = BorderNavy,
    error = CoralAlert,
    onError = MidnightNavy
)

private val LightColorScheme = lightColorScheme(
    primary = AntiqueGold,
    onPrimary = Color.White,
    primaryContainer = DawnSandElevated,
    onPrimaryContainer = NavyInk,
    secondary = NavyInk,
    onSecondary = Color.White,
    secondaryContainer = DawnSandElevated,
    onSecondaryContainer = NavyInk,
    background = DawnPearlBg,
    onBackground = NavyInk,
    surface = DawnCreamSurface,
    onSurface = NavyInk,
    surfaceVariant = DawnSandElevated,
    onSurfaceVariant = SlateInk,
    outline = DawnBorder,
    error = CoralDeep,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun IstaiqizFajrTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val palette = if (useDark) DarkFajrPalette else LightFajrPalette

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalFajrPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
