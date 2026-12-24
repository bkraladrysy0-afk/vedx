package com.videx.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VidexDarkColorScheme = darkColorScheme(
    primary = CinemaCyan,
    onPrimary = ObsidianBg,
    primaryContainer = CinemaCyanContainer,
    onPrimaryContainer = CinemaCyan,
    secondary = SolarGold,
    onSecondary = ObsidianBg,
    secondaryContainer = SolarGoldContainer,
    onSecondaryContainer = SolarGold,
    tertiary = EmeraldSuccess,
    onTertiary = ObsidianBg,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldSuccess,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = DeepSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = DeepSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = ElevatedSurface,
    surfaceContainerHighest = ElevatedSurface,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = RoseError,
    onError = ObsidianBg,
    errorContainer = RoseContainer,
    onErrorContainer = RoseError
)

private val VidexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VidexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VidexDarkColorScheme,
        typography = VidexTypography,
        shapes = VidexShapes,
        content = content
    )
}
