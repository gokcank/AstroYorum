package com.gokcank.astroyorum.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun loveAccentColor(): Color = if (LocalIsDarkTheme.current) RoseQuartz else RoseQuartzLight

// Holografik aydınlık tema
private val AstroLightColorScheme = lightColorScheme(
    primary = Color(0xFF8A6400),
    onPrimary = AstroBackground,
    primaryContainer = GoldenDim,
    onPrimaryContainer = Color(0xFF5C4300),

    secondary = Color(0xFF7B2CBF),
    onSecondary = AstroDarkText,
    secondaryContainer = Color(0xFFEBD9FC),
    onSecondaryContainer = Color(0xFF5A189A),

    tertiary = Color(0xFF007796),
    onTertiary = AstroBackground,
    tertiaryContainer = Color(0xFFD8F3FA),
    onTertiaryContainer = Color(0xFF004E64),

    background = AstroBackground,
    onBackground = AstroText,

    surface = AstroSurface,
    onSurface = AstroText,
    surfaceVariant = Color(0xCCFFFFFF),
    onSurfaceVariant = AstroTextSecondary,

    outline = Color(0x336B21A8),
    outlineVariant = Color(0x1F6B21A8),

    error = Color(0xFFFF6B6B),
    onError = AstroBackground,
)

private val AstroDarkColorScheme = darkColorScheme(
    primary = GoldenStardust,
    onPrimary = AstroDarkBackground,
    primaryContainer = GoldenDim,
    onPrimaryContainer = GoldenStardust,

    secondary = NebulaPurple,
    onSecondary = AstroDarkText,
    secondaryContainer = AstroDarkCard,
    onSecondaryContainer = AstroLavender,

    tertiary = AquaGlow,
    onTertiary = AstroDarkBackground,
    tertiaryContainer = AstroDarkCardLight,
    onTertiaryContainer = AquaGlow,

    background = AstroDarkBackground,
    onBackground = AstroDarkText,

    surface = AstroDarkSurface,
    onSurface = AstroDarkText,
    surfaceVariant = AstroDarkCard,
    onSurfaceVariant = AstroDarkTextSecondary,

    outline = AstroDarkCardLight,
    outlineVariant = AstroDarkCard,

    error = Color(0xFFFF6B6B),
    onError = AstroDarkBackground,
)

@Composable
fun AstroYorumTheme(
    themePref: Int = 0, // 0 = System, 1 = Light, 2 = Dark
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themePref) {
        1 -> false
        2 -> true
        else -> darkTheme
    }

    val colorScheme = if (useDarkTheme) {
        AstroDarkColorScheme
    } else {
        AstroLightColorScheme
    }

    CompositionLocalProvider(LocalIsDarkTheme provides useDarkTheme) {
        androidx.compose.material3.MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
