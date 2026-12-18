package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NetworkModeDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    primaryContainer = ElectricBlueDark,
    onPrimaryContainer = TextPrimary,
    secondary = CyanGlow,
    onSecondary = DeepNavy,
    secondaryContainer = NavyCardElevated,
    onSecondaryContainer = CyanSoft,
    tertiary = VioletAccent,
    onTertiary = TextPrimary,
    tertiaryContainer = NavyCardElevated,
    onTertiaryContainer = VioletSoft,
    background = DeepNavy,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    outline = NavyBorder,
    outlineVariant = NavyBorderBright,
    error = RoseError,
    onError = TextPrimary,
    errorContainer = RoseContainer,
    onErrorContainer = TextPrimary
)

val NetworkModeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NetworkModeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NetworkModeDarkColorScheme,
        typography = NetworkModeTypography,
        shapes = NetworkModeShapes,
        content = content
    )
}
