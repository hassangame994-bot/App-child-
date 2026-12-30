package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NoorLightColorScheme = lightColorScheme(
    primary = NoorCoral,
    onPrimary = Color.White,
    primaryContainer = NoorSoftPeach,
    onPrimaryContainer = NoorCoralDark,
    secondary = NoorTeal,
    onSecondary = Color.White,
    secondaryContainer = NoorSoftMint,
    onSecondaryContainer = NoorTealDark,
    tertiary = NoorLavender,
    onTertiary = Color.White,
    tertiaryContainer = NoorSoftLavender,
    onTertiaryContainer = NoorLavenderDark,
    background = NoorCreamBg,
    onBackground = NoorInk,
    surface = NoorWarmSurface,
    onSurface = NoorInk,
    surfaceVariant = NoorSoftPeach,
    onSurfaceVariant = NoorInkMuted,
    outline = NoorOutline,
    error = NoorRose,
    onError = Color.White
)

private val NoorBedtimeColorScheme = darkColorScheme(
    primary = Color(0xFFFFB74D),
    onPrimary = Color(0xFF1F160A),
    primaryContainer = Color(0xFF3A2C1D),
    onPrimaryContainer = Color(0xFFFFE4B5),
    secondary = Color(0xFF4FD1C5),
    onSecondary = Color(0xFF0A2422),
    secondaryContainer = Color(0xFF1A3432),
    onSecondaryContainer = Color(0xFFB2F5EA),
    tertiary = Color(0xFFB794F4),
    onTertiary = Color(0xFF1A1230),
    tertiaryContainer = Color(0xFF2B2246),
    onTertiaryContainer = Color(0xFFE9D8FD),
    background = Color(0xFF121826),
    onBackground = Color(0xFFF6EFE6),
    surface = Color(0xFF1B2336),
    onSurface = Color(0xFFF6EFE6),
    surfaceVariant = Color(0xFF242E44),
    onSurfaceVariant = Color(0xFFC7CEDB),
    outline = Color(0xFF334155),
    error = Color(0xFFFB7185),
    onError = Color(0xFF2E0810)
)

val LocalBedtimeMode = androidx.compose.runtime.compositionLocalOf { false }

private val NoorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorKidsTheme(
    bedtimeMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (bedtimeMode) NoorBedtimeColorScheme else NoorLightColorScheme
    androidx.compose.runtime.CompositionLocalProvider(LocalBedtimeMode provides bedtimeMode) {
        MaterialTheme(
            colorScheme = scheme,
            typography = NoorTypography,
            shapes = NoorShapes,
            content = content
        )
    }
}
