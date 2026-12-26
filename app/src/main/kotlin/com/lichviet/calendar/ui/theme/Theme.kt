package com.lichviet.calendar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lichviet.calendar.data.preferences.ThemeMode
import com.lichviet.calendar.data.preferences.UserSettings

private val LightBackground = Color(0xFFF8F6F3)
private val LightSurface = Color(0xFFFFFFFF)
private val DarkBackground = Color(0xFF12100E)
private val DarkSurface = Color(0xFF1D1A17)

private val LichVietTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
)

@Composable
fun LichVietTheme(
    settings: UserSettings,
    content: @Composable () -> Unit,
) {
    val dark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val key = settings.themeColor
    val primary = ThemePalette.primary(key, dark)
    val container = ThemePalette.primaryContainer(key, dark)
    val onContainer = ThemePalette.onPrimaryContainer(key, dark)

    val colors = if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF101010),
            primaryContainer = container,
            onPrimaryContainer = onContainer,
            secondary = primary,
            background = DarkBackground,
            onBackground = Color(0xFFEDE7E1),
            surface = DarkSurface,
            onSurface = Color(0xFFEDE7E1),
            surfaceVariant = Color(0xFF2A2622),
            onSurfaceVariant = Color(0xFFCFC7BF),
            outline = Color(0xFF8A817A),
            error = Color(0xFFFFB4AB),
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = container,
            onPrimaryContainer = onContainer,
            secondary = primary,
            background = LightBackground,
            onBackground = Color(0xFF1D1B18),
            surface = LightSurface,
            onSurface = Color(0xFF1D1B18),
            surfaceVariant = Color(0xFFF1ECE6),
            onSurfaceVariant = Color(0xFF4E4842),
            outline = Color(0xFF8C847C),
            error = Color(0xFFB3261E),
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = LichVietTypography,
        content = content,
    )
}
