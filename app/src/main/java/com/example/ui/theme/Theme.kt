package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class FocusMitraPalette(
    val pink: Color,
    val pinkAccent: Color,
    val lavender: Color,
    val lavenderAccent: Color,
    val green: Color,
    val greenAccent: Color,
    val yellow: Color,
    val yellowAccent: Color,
    val peach: Color,
    val peachAccent: Color,
    val blue: Color,
    val blueAccent: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
)

private val LightPalette = FocusMitraPalette(
    pink = LightPink,
    pinkAccent = LightPinkAccent,
    lavender = LightLavender,
    lavenderAccent = LightLavenderAccent,
    green = LightGreen,
    greenAccent = LightGreenAccent,
    yellow = LightYellow,
    yellowAccent = LightYellowAccent,
    peach = LightPeach,
    peachAccent = LightPeachAccent,
    blue = LightBlue,
    blueAccent = LightBlueAccent,
    cardBorder = LightBorder,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    isDark = false,
)

private val DarkPalette = FocusMitraPalette(
    pink = DarkPink,
    pinkAccent = DarkPinkAccent,
    lavender = DarkLavender,
    lavenderAccent = DarkLavenderAccent,
    green = DarkGreen,
    greenAccent = DarkGreenAccent,
    yellow = DarkYellow,
    yellowAccent = DarkYellowAccent,
    peach = DarkPeach,
    peachAccent = DarkPeachAccent,
    blue = DarkBlue,
    blueAccent = DarkBlueAccent,
    cardBorder = DarkBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    isDark = true,
)

val LocalFocusMitraPalette = staticCompositionLocalOf { LightPalette }

private val LightColors = lightColorScheme(
    primary = LightLavenderAccent,
    onPrimary = Color.White,
    primaryContainer = LightLavender,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightPinkAccent,
    onSecondary = Color.White,
    secondaryContainer = LightPink,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightGreenAccent,
    onTertiary = Color.White,
    tertiaryContainer = LightGreen,
    onTertiaryContainer = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = Color(0xFFB44C62),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = DarkLavenderAccent,
    onPrimary = Color(0xFF1F1730),
    primaryContainer = DarkLavender,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkPinkAccent,
    onSecondary = Color(0xFF331829),
    secondaryContainer = DarkPink,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkGreenAccent,
    onTertiary = Color(0xFF12281C),
    tertiaryContainer = DarkGreen,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFE58C9E),
    onError = Color(0xFF3B121D),
)

val FocusMitraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

@Composable
fun FocusMitraTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (useDark) DarkPalette else LightPalette
    val colorScheme = if (useDark) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalFocusMitraPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FocusMitraTypography,
            shapes = FocusMitraShapes,
            content = content
        )
    }
}

object FocusMitraTokens {
    val palette: FocusMitraPalette
        @Composable get() = LocalFocusMitraPalette.current
}
