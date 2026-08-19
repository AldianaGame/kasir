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
    primary = SleekDarkIndigoPrimary,
    onPrimary = Color(0xFF001F6E),
    primaryContainer = SleekDarkIndigoContainer,
    onPrimaryContainer = Color(0xFFDBE1FF),
    secondary = Color(0xFFD0BCFF),
    onSecondary = Color(0xFF381E72),
    secondaryContainer = SleekDarkLavenderContainer,
    onSecondaryContainer = Color(0xFFEADDFF),
    tertiary = Color(0xFFA5EEFF),
    onTertiary = Color(0xFF003647),
    tertiaryContainer = SleekDarkIceBlueContainer,
    onTertiaryContainer = Color(0xFFD7EFFE),
    background = SleekDarkBackground,
    onBackground = SleekDarkOnBackground,
    surface = SleekDarkSurface,
    onSurface = SleekDarkOnSurface,
    surfaceVariant = SleekDarkSurfaceVariant,
    onSurfaceVariant = SleekDarkOnSurfaceVariant,
    outline = SleekDarkOutline,
    outlineVariant = SleekDarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = SleekIndigoPrimary,
    onPrimary = SleekIndigoOnPrimary,
    primaryContainer = SleekIndigoContainer,
    onPrimaryContainer = SleekIndigoOnContainer,
    secondary = SleekLavenderSecondary,
    onSecondary = Color.White,
    secondaryContainer = SleekLavenderContainer,
    onSecondaryContainer = SleekLavenderOnContainer,
    tertiary = SleekIceBlueTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SleekIceBlueContainer,
    onTertiaryContainer = SleekIceBlueOnContainer,
    background = SleekBackground,
    onBackground = SleekOnBackground,
    surface = SleekSurface,
    onSurface = SleekOnSurface,
    surfaceVariant = SleekSurfaceVariant,
    onSurfaceVariant = SleekOnSurfaceVariant,
    outline = SleekOutline,
    outlineVariant = SleekOutlineVariant
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
