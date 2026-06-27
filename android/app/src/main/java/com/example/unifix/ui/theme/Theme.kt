package com.example.unifix.ui.theme

import android.app.Activity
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
    primary = BpsuRedDarkMode,
    secondary = BpsuGold,
    tertiary = BpsuRed,
    background = BpsuSurfaceDark,
    surface = Color(0xFF261D1D),
    surfaceVariant = BpsuSurfaceVariantDark,
    onPrimary = Color(0xFF3B0000),
    onSecondary = Color(0xFF3D2F00),
    onTertiary = Color.White,
    onBackground = Color(0xFFFFEDEC),
    onSurface = Color(0xFFFFEDEC),
    onSurfaceVariant = Color(0xFFE8CACA),
)

private val LightColorScheme = lightColorScheme(
    primary = BpsuRed,
    secondary = BpsuGold,
    tertiary = BpsuDarkRed,
    background = BpsuSurface,
    surface = Color.White,
    surfaceVariant = BpsuSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color(0xFF2E2200),
    onTertiary = Color.White,
    onBackground = BpsuText,
    onSurface = BpsuText,
    onSurfaceVariant = BpsuMutedText,
)

@Composable
fun UnifixTheme(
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
