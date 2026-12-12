package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorAlphaOutline = NeonBlue.copy(alpha = 0.25f)
private val ErrorContainerDark = StatusDisconnectedRed.copy(alpha = 0.16f)

private val PredictorDarkColorScheme = darkColorScheme(
    primary = NeonBlue,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepAzure,
    onPrimaryContainer = HyperCyan,
    secondary = ElectricCobalt,
    onSecondary = TextPrimary,
    secondaryContainer = GlassSurfaceElevated,
    onSecondaryContainer = HyperCyan,
    tertiary = StatusVerifiedCyan,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = VoidDeep,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassOutline,
    outlineVariant = ColorAlphaOutline,
    error = StatusDisconnectedRed,
    onError = TextPrimary,
    errorContainer = ErrorContainerDark,
    onErrorContainer = StatusDisconnectedRed
)

val PredictorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PredictorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PredictorDarkColorScheme,
        typography = PredictorTypography,
        shapes = PredictorShapes,
        content = content
    )
}
