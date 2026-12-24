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
    primary = ElectricSapphire,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A3666),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = SoftCyanAccent,
    onSecondary = Color(0xFF002338),
    tertiary = WarmGoldSparkle,
    background = ObsidianBackground,
    onBackground = Color(0xFFF3F4F6),
    surface = ObsidianSurface,
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF2E3039),
    error = CoralAlert
)

private val LightColorScheme = lightColorScheme(
    primary = DeepSapphire,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    tertiary = Color(0xFFD97706),
    background = CloudBackground,
    onBackground = InkPrimary,
    surface = CloudSurface,
    onSurface = InkPrimary,
    surfaceVariant = CloudCard,
    onSurfaceVariant = InkSecondary,
    outline = Color(0xFFD1D5DB),
    error = Color(0xFFDC2626)
)

@Composable
fun SmartKeyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
