package com.example.english_lern.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = LeafGreen,
    onPrimary = Color.White,
    primaryContainer = CorrectGreenSoft,
    onPrimaryContainer = Color(0xFF1F4E00),
    secondary = SunOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4B8),
    onSecondaryContainer = Color(0xFF5A3500),
    tertiary = SkyBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD3ECFF),
    onTertiaryContainer = Color(0xFF00344F),
    background = CreamBackground,
    onBackground = TextDark,
    surface = CreamBackground,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFF1EADC),
    onSurfaceVariant = TextSoft,
    surfaceContainerLow = CardWhite,
    error = ErrorRed,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = LeafGreenLight,
    onPrimary = Color(0xFF143300),
    primaryContainer = Color(0xFF2F5B00),
    onPrimaryContainer = CorrectGreenSoft,
    secondary = Color(0xFFFFB84D),
    onSecondary = Color(0xFF4A2E00),
    secondaryContainer = Color(0xFF6B4400),
    onSecondaryContainer = Color(0xFFFFE4B8),
    tertiary = Color(0xFF5AC8FA),
    onTertiary = Color(0xFF00344F),
    background = DarkBackground,
    onBackground = Color(0xFFF0EDE4),
    surface = DarkBackground,
    onSurface = Color(0xFFF0EDE4),
    surfaceVariant = Color(0xFF3A4030),
    onSurfaceVariant = Color(0xFFC4C4B8),
    surfaceContainerLow = DarkSurface,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4A0000),
)

@Composable
fun English_LernTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Фирменная палитра важнее системной: dynamic color выключен по умолчанию
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
