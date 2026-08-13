package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonPrimaryDark,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = RoseGoldSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF531124),
    onSecondaryContainer = RoseGoldLight,
    tertiary = GoldAccent,
    onTertiary = Color.Black,
    background = VelvetDarkBackground,
    onBackground = Color(0xFFF8EFEF),
    surface = VelvetDarkSurface,
    onSurface = Color(0xFFF8EFEF),
    surfaceVariant = VelvetDarkCard,
    onSurfaceVariant = Color(0xFFE2C2C6),
    outline = VelvetDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimaryDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = RoseGoldSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E2),
    onSecondaryContainer = Color(0xFF3E001D),
    tertiary = Color(0xFFC78F00),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = Color(0xFF231A1B),
    surface = LightSurface,
    onSurface = Color(0xFF231A1B),
    surfaceVariant = Color(0xFFF5DDDF),
    onSurfaceVariant = Color(0xFF524345),
    outline = LightCardBorder
)

@Composable
fun PaqueraFrasesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
