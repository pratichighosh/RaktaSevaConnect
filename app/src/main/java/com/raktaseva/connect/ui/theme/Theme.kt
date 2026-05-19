package com.raktaseva.connect.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = RedPrimary,
    onPrimary = NeutralWhite,
    primaryContainer = RedLighter,
    onPrimaryContainer = RedDarker,
    secondary = RedDark,
    onSecondary = NeutralWhite,
    secondaryContainer = RedSurface,
    onSecondaryContainer = RedDark,
    tertiary = AccentGreen,
    onTertiary = NeutralWhite,
    background = NeutralWhite,
    onBackground = NeutralGray900,
    surface = NeutralWhite,
    onSurface = NeutralGray900,
    surfaceVariant = NeutralGray100,
    onSurfaceVariant = NeutralGray600,
    outline = NeutralGray300,
    outlineVariant = NeutralGray200,
    error = RedPrimary,
    onError = NeutralWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = RedLight,
    onPrimary = RedDarker,
    primaryContainer = RedDark,
    onPrimaryContainer = RedLighter,
    secondary = RedLighter,
    onSecondary = RedDarker,
    secondaryContainer = RedSurfaceDark,
    onSecondaryContainer = RedLighter,
    tertiary = AccentGreenLight,
    onTertiary = NeutralBlack,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = NeutralGray400,
    outline = NeutralGray600,
    outlineVariant = NeutralGray700,
    error = RedLight,
    onError = RedDarker
)

@Composable
fun RaktaSevaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RaktaSevaTypography,
        shapes = RaktaSevaShapes,
        content = content
    )
}
