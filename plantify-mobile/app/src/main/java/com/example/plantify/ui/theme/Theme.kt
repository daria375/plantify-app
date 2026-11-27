
package com.example.plantify.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PlantifyGreen,
    onPrimary = PlantifySurface,

    secondary = PlantifyGreenDark,
    onSecondary = PlantifySurface,

    tertiary = PlantifyGreenLight,
    onTertiary = PlantifyText,

    background = PlantifyBackground,
    onBackground = PlantifyText,

    surface = PlantifySurface,
    onSurface = PlantifyText,

    surfaceVariant = PlantifySurfaceVariant,
    onSurfaceVariant = PlantifyMuted,

    outline = PlantifyBorder,

    error = PlantifyError,
    onError = PlantifySurface
)

private val DarkColorScheme = darkColorScheme(
    primary = PlantifyDarkGreen,
    onPrimary = PlantifyDarkBackground,

    secondary = PlantifyGreenLight,
    onSecondary = PlantifyText,

    tertiary = PlantifyGreen,
    onTertiary = PlantifySurface,

    background = PlantifyDarkBackground,
    onBackground = PlantifyDarkText,

    surface = PlantifyDarkSurface,
    onSurface = PlantifyDarkText,

    surfaceVariant = PlantifyDarkSurfaceVariant,
    onSurfaceVariant = PlantifyDarkMuted,

    outline = PlantifyMuted,

    error = PlantifyError,
    onError = PlantifySurface
)

@Composable
fun PlantifyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
