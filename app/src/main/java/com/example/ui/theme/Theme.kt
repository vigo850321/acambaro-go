package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AcambaroLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = SecondaryTerracotta,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = TertiaryEmerald,
    onTertiary = OnTertiary,
    background = SurfaceCream,
    onBackground = OnSurfaceForest,
    surface = SurfaceCream,
    onSurface = OnSurfaceForest,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceVariantSage,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = OutlineSage,
    outlineVariant = OutlineVariantSage,
    error = ErrorRed,
    onError = OnErrorWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

val AcambaroShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AcambaroGoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AcambaroLightColorScheme,
        typography = AppTypography,
        shapes = AcambaroShapes,
        content = content
    )
}
