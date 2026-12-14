package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StayEaseLightColorScheme = lightColorScheme(
    primary = StayPrimary,
    onPrimary = StayOnPrimary,
    primaryContainer = StayPrimaryContainer,
    onPrimaryContainer = StayOnPrimaryContainer,
    secondary = StaySecondary,
    onSecondary = StayOnSecondary,
    secondaryContainer = StaySecondaryContainer,
    onSecondaryContainer = StayOnSecondaryContainer,
    tertiary = StayTertiary,
    onTertiary = StayOnTertiary,
    tertiaryContainer = StayTertiaryContainer,
    onTertiaryContainer = StayOnTertiaryContainer,
    background = StayBackground,
    onBackground = StayOnBackground,
    surface = StaySurface,
    onSurface = StayOnSurface,
    surfaceVariant = StaySurfaceVariant,
    onSurfaceVariant = StayOnSurfaceVariant,
    surfaceContainerLowest = StaySurfaceContainerLowest,
    surfaceContainerLow = StaySurfaceContainerLow,
    surfaceContainer = StaySurfaceContainer,
    surfaceContainerHigh = StaySurfaceContainerHigh,
    surfaceContainerHighest = StaySurfaceContainerHighest,
    outline = StayOutline,
    outlineVariant = StayOutlineVariant,
    inverseSurface = StayInverseSurface,
    inverseOnSurface = StayInverseOnSurface,
    inversePrimary = StayInversePrimary,
    error = StayError,
    onError = StayOnError,
    errorContainer = StayErrorContainer,
    onErrorContainer = StayOnErrorContainer,
)

private val StayEaseDarkColorScheme = darkColorScheme(
    primary = StayInversePrimary,
    onPrimary = StayOnPrimaryFixed,
    primaryContainer = StayPrimary,
    onPrimaryContainer = StayPrimaryFixed,
    secondary = StaySecondaryContainer,
    onSecondary = StayOnSecondary,
    secondaryContainer = StaySecondary,
    onSecondaryContainer = StayOnSecondary,
    tertiary = StayTertiaryFixed,
    onTertiary = StayOnTertiaryFixed,
    tertiaryContainer = StayTertiary,
    onTertiaryContainer = StayOnTertiary,
    background = StayDarkSurface,
    onBackground = StayDarkOnSurface,
    surface = StayDarkSurface,
    onSurface = StayDarkOnSurface,
    surfaceVariant = StayDarkSurfaceContainerHigh,
    onSurfaceVariant = StayDarkOnSurfaceVariant,
    surfaceContainerLowest = StayDarkSurfaceContainerLowest,
    surfaceContainerLow = StayDarkSurfaceContainerLow,
    surfaceContainer = StayDarkSurfaceContainer,
    surfaceContainerHigh = StayDarkSurfaceContainerHigh,
    surfaceContainerHighest = StayDarkSurfaceContainerHigh,
    outline = StayOutline,
    outlineVariant = StayOnSurfaceVariant,
    inverseSurface = StaySurface,
    inverseOnSurface = StayOnSurface,
    inversePrimary = StayPrimary,
    error = StayErrorContainer,
    onError = StayOnErrorContainer,
    errorContainer = StayError,
    onErrorContainer = StayErrorContainer,
)

val StayEaseShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun StayEaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) StayEaseDarkColorScheme else StayEaseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StayEaseTypography,
        shapes = StayEaseShapes,
        content = content,
    )
}
