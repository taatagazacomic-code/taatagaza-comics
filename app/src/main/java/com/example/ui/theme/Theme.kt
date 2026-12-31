package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = VermilionPrimary,
    onPrimary = Color(0xFF1A0905),
    primaryContainer = VermilionContainerDark,
    onPrimaryContainer = VermilionSoft,
    secondary = AmberSecondary,
    onSecondary = Color(0xFF211700),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = AmberSecondary,
    tertiary = LiveEmerald,
    onTertiary = Color(0xFF002416),
    tertiaryContainer = LiveEmeraldContainerDark,
    onTertiaryContainer = LiveEmerald,
    background = InkBackground,
    onBackground = InkOnSurface,
    surface = InkSurface,
    onSurface = InkOnSurface,
    surfaceVariant = InkSurfaceContainer,
    onSurfaceVariant = InkOnSurfaceVariant,
    surfaceContainerLowest = InkBackground,
    surfaceContainerLow = InkSurfaceContainerLow,
    surfaceContainer = InkSurfaceContainer,
    surfaceContainerHigh = InkSurfaceContainerHigh,
    surfaceContainerHighest = InkSurfaceContainerHighest,
    outline = InkOutline,
    outlineVariant = InkOutlineVariant,
    error = ErrorDark,
    errorContainer = ErrorContainerDark,
)

private val LightColorScheme = lightColorScheme(
    primary = VermilionDeep,
    onPrimary = Color.White,
    primaryContainer = VermilionContainerLight,
    onPrimaryContainer = Color(0xFF420D00),
    secondary = AmberDeep,
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF3A2500),
    tertiary = LiveEmeraldDeep,
    onTertiary = Color.White,
    tertiaryContainer = LiveEmeraldContainerLight,
    onTertiaryContainer = Color(0xFF002E1C),
    background = PaperBackground,
    onBackground = PaperOnSurface,
    surface = PaperSurface,
    onSurface = PaperOnSurface,
    surfaceVariant = PaperSurfaceContainer,
    onSurfaceVariant = PaperOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PaperSurfaceContainerLow,
    surfaceContainer = PaperSurfaceContainer,
    surfaceContainerHigh = PaperSurfaceContainerHigh,
    surfaceContainerHighest = PaperSurfaceContainerHighest,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = ErrorLight,
    errorContainer = ErrorContainerLight,
)

@Composable
fun TaatagazaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TaatagazaTypography,
        shapes = TaatagazaShapes,
        content = content,
    )
}
