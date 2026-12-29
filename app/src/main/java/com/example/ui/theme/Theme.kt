package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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

private val NoorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorKidsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoorLightColorScheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}
