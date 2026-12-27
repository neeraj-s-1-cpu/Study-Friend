package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoPrimaryDark,
    secondary = AcademicBlue,
    onSecondary = Color.White,
    secondaryContainer = AcademicBlueContainer,
    onSecondaryContainer = Color(0xFF1E40AF),
    tertiary = EmeraldTeal,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Color(0xFF065F46),
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFF991B1B),
    background = LavenderCanvas,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantTint,
    onSurfaceVariant = InkSecondary,
    outline = OutlineLavender,
    outlineVariant = Color(0xFFECE9F8)
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF1B0F4E),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFE6DEFF),
    secondary = Color(0xFF7BB0FF),
    onSecondary = Color(0xFF0D2D5E),
    secondaryContainer = Color(0xFF1B3A6B),
    onSecondaryContainer = Color(0xFFD6E6FF),
    tertiary = Color(0xFF4CD9B0),
    onTertiary = Color(0xFF05382B),
    tertiaryContainer = Color(0xFF124D3E),
    onTertiaryContainer = Color(0xFFC4F5E6),
    error = Color(0xFFFF8989),
    onError = Color(0xFF560A0A),
    errorContainer = Color(0xFF691818),
    onErrorContainer = Color(0xFFFFDADA),
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF28253F)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Defaulting to the bright lavender-white academic theme requested in the brief.
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
