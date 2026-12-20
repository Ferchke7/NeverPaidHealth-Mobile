package dev.neverpaid.health.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoyalLightColorScheme = lightColorScheme(
    primary = LightDudaPalette.ctaBg,
    onPrimary = LightDudaPalette.ctaFg,
    primaryContainer = LightDudaPalette.surfaceLilac,
    onPrimaryContainer = LightDudaPalette.textPrimary,
    secondary = LightDudaPalette.emeraldInk,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = LightDudaPalette.emeraldBg,
    onSecondaryContainer = LightDudaPalette.textPrimary,
    tertiary = LightDudaPalette.emeraldInk,
    onTertiary = Color(0xFFFFFFFF),
    error = LightDudaPalette.crimsonInk,
    onError = Color(0xFFFFFFFF),
    background = LightDudaPalette.royalCanvas,
    onBackground = LightDudaPalette.textPrimary,
    surface = LightDudaPalette.surfaceWhite,
    onSurface = LightDudaPalette.textPrimary,
    surfaceVariant = LightDudaPalette.royalWell,
    onSurfaceVariant = LightDudaPalette.textSecondary,
    outline = LightDudaPalette.borderLilacStrong,
    outlineVariant = LightDudaPalette.borderLilac
)

private val RoyalDarkColorScheme = darkColorScheme(
    primary = DarkDudaPalette.ctaBg,
    onPrimary = DarkDudaPalette.ctaFg,
    primaryContainer = DarkDudaPalette.surfaceLilac,
    onPrimaryContainer = DarkDudaPalette.textPrimary,
    secondary = DarkDudaPalette.emeraldInk,
    onSecondary = Color(0xFF0A2018),
    secondaryContainer = DarkDudaPalette.emeraldBg,
    onSecondaryContainer = DarkDudaPalette.textPrimary,
    tertiary = DarkDudaPalette.emeraldInk,
    onTertiary = Color(0xFF0A2018),
    error = DarkDudaPalette.crimsonInk,
    onError = Color(0xFF28080E),
    background = DarkDudaPalette.royalCanvas,
    onBackground = DarkDudaPalette.textPrimary,
    surface = DarkDudaPalette.surfaceWhite,
    onSurface = DarkDudaPalette.textPrimary,
    surfaceVariant = DarkDudaPalette.royalWell,
    onSurfaceVariant = DarkDudaPalette.textSecondary,
    outline = DarkDudaPalette.borderLilacStrong,
    outlineVariant = DarkDudaPalette.borderLilac
)

val GymShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NeverPaidHealthTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    DudaRoyalTheme(darkTheme = darkTheme, content = content)
}

@Composable
fun DudaRoyalTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkDudaPalette else LightDudaPalette
    CompositionLocalProvider(LocalDudaColors provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) RoyalDarkColorScheme else RoyalLightColorScheme,
            typography = AthleticTypography,
            shapes = GymShapes,
            content = content
        )
    }
}
