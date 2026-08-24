package com.example.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = ImmersiveIceBlue,
    onPrimary = ImmersiveDeepNavy,
    primaryContainer = ImmersiveIceBlueLight,
    onPrimaryContainer = ImmersiveDeepNavy,
    secondary = ImmersiveIceBlueLight,
    onSecondary = ImmersiveDeepNavy,
    secondaryContainer = ImmersiveDarkSurfaceVariant,
    onSecondaryContainer = ImmersiveIceBlueLight,
    tertiary = ImmersiveNeonGreen,
    onTertiary = Color.Black,
    tertiaryContainer = ImmersiveGreenContainer,
    onTertiaryContainer = ImmersiveNeonGreen,
    background = ImmersiveDarkBg,
    onBackground = ImmersiveTextPrimary,
    surface = ImmersiveDarkCard,
    onSurface = ImmersiveTextPrimary,
    surfaceVariant = ImmersiveDarkSurfaceVariant,
    onSurfaceVariant = ImmersiveTextSecondary,
    outline = ImmersiveBorder,
    outlineVariant = ImmersiveBorderMuted,
    error = ImmersiveErrorRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    primaryContainer = ImmersiveIceBlueLight,
    onPrimaryContainer = ImmersiveDeepNavy,
    secondary = Color(0xFF00639B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC2E7FF),
    onSecondaryContainer = Color(0xFF001D35),
    tertiary = ImmersiveNeonGreen,
    onTertiary = Color.White,
    background = ImmersiveLightBg,
    onBackground = ImmersiveLightTextPrimary,
    surface = ImmersiveLightSurface,
    onSurface = ImmersiveLightTextPrimary,
    surfaceVariant = ImmersiveLightCard,
    onSurfaceVariant = ImmersiveLightTextSecondary,
    outline = ImmersiveLightBorder,
    error = ImmersiveErrorRed
)

@Composable
fun VirtualAnantaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep distinctive cyber theme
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
