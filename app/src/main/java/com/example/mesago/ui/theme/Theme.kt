package com.example.mesago.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MesaGoColorScheme = lightColorScheme(
    primary = MesaGoRed,
    secondary = MesaGoGray,
    tertiary = MesaGoRedDark,

    background = MesaGoBackground,
    surface = MesaGoWhite,

    onPrimary = MesaGoWhite,
    onSecondary = MesaGoBlack,
    onTertiary = MesaGoWhite,

    onBackground = MesaGoBlack,
    onSurface = MesaGoBlack,
    onSurfaceVariant = Color(0xFF66615F),
    surfaceContainerLow = Color(0xFFF7F5F3),
    surfaceContainerHigh = Color(0xFFEDEAE7),
    primaryContainer = Color(0xFFFCE4EC),
    tertiaryContainer = Color(0xFFE3F5E8),
    onTertiaryContainer = Color(0xFF246429)
)

private val MesaGoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF68000A),
    primaryContainer = Color(0xFF551B23),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFD9C2BF),
    onSecondary = Color(0xFF3C2C2A),
    background = Color(0xFF171313),
    surface = Color(0xFF201A1A),
    onBackground = Color(0xFFF3E8E6),
    onSurface = Color(0xFFF3E8E6),
    onSurfaceVariant = Color(0xFFCDC0BE),
    surfaceContainerLow = Color(0xFF1C1717),
    surfaceContainerHigh = Color(0xFF302828),
    tertiaryContainer = Color(0xFF233C29),
    onTertiaryContainer = Color(0xFFA6D9AE)
)

@Composable
fun MesaGoTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MesaGoDarkColorScheme else MesaGoColorScheme,
        typography = Typography,
        content = content
    )
}