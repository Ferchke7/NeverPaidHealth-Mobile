package dev.neverpaid.health.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// "illogical-impulse (end-4/dots-hyprland) · Material 3 Expressive" Design System Tokens
@Immutable
data class DudaColorPalette(
    val royalCanvas: Color,
    val royalWell: Color,
    val surfaceWhite: Color,
    val surfaceLilac: Color,
    val surfaceLilacPressed: Color,
    val borderLilac: Color,
    val borderLilacStrong: Color,
    val textPrimary: Color,
    val textSoft: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val emeraldBg: Color,
    val emeraldBorder: Color,
    val amberSubtle: Color,
    val infoAccentLight: Color,
    val crimsonSubtle: Color,
    val chartNavyBar: Color,
    val violetInk: Color
)

val LightDudaPalette = DudaColorPalette(
    royalCanvas = Color(0xFFF3F3F7),
    royalWell = Color(0xFFECECF2),
    surfaceWhite = Color(0xFFFFFFFF),
    surfaceLilac = Color(0xFFF1EBFE),
    surfaceLilacPressed = Color(0xFFE3D5FD),
    borderLilac = Color(0xFFE3E3EC),
    borderLilacStrong = Color(0xFFD2D2DF),
    textPrimary = Color(0xFF16161D),
    textSoft = Color(0xFF3E3E4E),
    textSecondary = Color(0xFF606074),
    textMuted = Color(0xFF8A8A9E),
    emeraldBg = Color(0xFFE6F7F0),
    emeraldBorder = Color(0xFFA7E3CA),
    amberSubtle = Color(0xFFFEF3C7),
    infoAccentLight = Color(0xFFE0F2FE),
    crimsonSubtle = Color(0xFFFEE2E2),
    chartNavyBar = Color(0xFF7C3AED),
    violetInk = Color(0xFF7C3AED)
)

// Obsidian layered charcoal + muted amethyst palette (matching ShareItUp)
val DarkDudaPalette = DudaColorPalette(
    royalCanvas = Color(0xFF0E0E11),
    royalWell = Color(0xFF141418),
    surfaceWhite = Color(0xFF18181D),
    surfaceLilac = Color(0xFF262038),
    surfaceLilacPressed = Color(0xFF302449),
    borderLilac = Color(0xFF2B2B36),
    borderLilacStrong = Color(0xFF454554),
    textPrimary = Color(0xFFEEEEF5),
    textSoft = Color(0xFFD0D0E0),
    textSecondary = Color(0xFFB2B2C7),
    textMuted = Color(0xFF7C7C92),
    emeraldBg = Color(0xFF132920),
    emeraldBorder = Color(0xFF1E4D3A),
    amberSubtle = Color(0xFF2B2212),
    infoAccentLight = Color(0xFF183345),
    crimsonSubtle = Color(0xFF2E171B),
    chartNavyBar = Color(0xFFB396FF),
    violetInk = Color(0xFFB396FF)
)

val LocalDudaColors = staticCompositionLocalOf { DarkDudaPalette }

// Dynamic Light/Dark Canvas, Surface, Border & Typography Inks
val RoyalCanvas: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.royalCanvas
val RoyalWell: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.royalWell
val SurfaceWhite: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.surfaceWhite
val SurfaceLilac: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.surfaceLilac
val SurfaceLilacPressed: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.surfaceLilacPressed
val BorderLilac: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.borderLilac
val BorderLilacStrong: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.borderLilacStrong

// Obsidian Muted Amethyst & Neutral Accents
val KineticVolt = Color(0xFF8B5CF6)           // Muted Obsidian Amethyst primary
val KineticVoltDark = Color(0xFF7C3AED)       // High-contrast amethyst on light canvas
val KineticCoral = Color(0xFFFBBF24)          // Muted Amber for streaks & PRs
val KineticCyan = Color(0xFF34D399)           // Calm Emerald for workouts & cardio
val KineticAiViolet = Color(0xFFB396FF)       // Soft Lavender for AI Coach
val KineticCarbonInk = Color(0xFFFFFFFF)      // Crisp white onPrimary ink

val VioletDeep = Color(0xFF141418)            // Obsidian charcoal hero start
val VioletRoyal = Color(0xFF18181D)           // Obsidian charcoal hero mid
val VioletPrimary = KineticVolt               // Primary brand accent & CTA
val VioletElectric = Color(0xFFB396FF)        // Soft amethyst highlight
val VioletSoft = KineticCyan                  // Secondary calm emerald accent
val VioletGlow = Color(0x227C3AED)            // Subtle translucent chart fill
val HeroMuted = Color(0xFFB2B2C7)             // Muted subtitle on dark cards
val InkWhite = Color(0xFFEEEEF5)              // Crisp off-white ink on dark surfaces
val RoyalVioletToolbarHex = "#0E0E11"

// Hero & KPI Gradients (Subtle Obsidian Charcoal)
val RoyalHeroBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF141418), Color(0xFF18181D), Color(0xFF1E1A2B))
)
val VioletButtonBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF7C3AED), Color(0xFF6D28D9))
)
val IndigoCardBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF18181D), Color(0xFF1E1E25))
)
val TealCardBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF132920), Color(0xFF1A382C))
)

// Semantic Status & Metric Tokens
val EmeraldSuccess = Color(0xFF80D8B8)        // M3 Mint — completed sets, active success
val EmeraldDark = Color(0xFF1D7A5F)
val EmeraldBg: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.emeraldBg
val EmeraldBorder: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.emeraldBorder

val AmberWarm = KineticCoral                  // M3 Peach-Coral — streaks, PRs, warm-ups
val AmberGold = Color(0xFFFFD180)
val AmberGoldSoft = Color(0xFFFFE0B2)
val AmberDark = Color(0xFFC65A38)
val AmberSubtle: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.amberSubtle

val InfoAccent = Color(0xFF8CD3FF)            // Soft Sky Cyan — hydration & CNS readiness
val InfoAccentLight: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.infoAccentLight
val CyanElectric = InfoAccent
val PurpleAccent = KineticAiViolet

val CrimsonRed = Color(0xFFEF4444)            // Errors, discard, fatigue alert
val CrimsonDark = Color(0xFFDC2626)
val CrimsonSubtle: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.crimsonSubtle

// Chart Dual-Bar Palette
val ChartNavyBar: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.chartNavyBar
val ChartVioletBar = Color(0xFF7C3AED)

// Typography Inks (Theme-Aware High Contrast)
val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.textPrimary
val TextSoft: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.textSoft
val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.textSecondary
val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.textMuted
val VioletInk: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.violetInk

// Semantic Compatibility Aliases
val DarkBackground: Color @Composable @ReadOnlyComposable get() = RoyalCanvas
val GymWell: Color @Composable @ReadOnlyComposable get() = RoyalWell
val DarkSurface: Color @Composable @ReadOnlyComposable get() = SurfaceWhite
val DarkSurfaceVariant: Color @Composable @ReadOnlyComposable get() = SurfaceWhite
val DarkSurfaceHigh: Color @Composable @ReadOnlyComposable get() = SurfaceLilac
val DarkSurfaceElevated: Color @Composable @ReadOnlyComposable get() = SurfaceLilacPressed
val AccentLime = VioletPrimary
val AccentLimePressed = VioletRoyal
val AccentLimeDark: Color @Composable @ReadOnlyComposable get() = BorderLilacStrong
val AccentLimeSubtle: Color @Composable @ReadOnlyComposable get() = SurfaceLilac
val AccentLimeGlow = VioletGlow
val IndigoElectric = VioletElectric
val IndigoDark: Color @Composable @ReadOnlyComposable get() = BorderLilacStrong
val IndigoSubtle: Color @Composable @ReadOnlyComposable get() = SurfaceLilac
val BorderSubtle: Color @Composable @ReadOnlyComposable get() = BorderLilac
val BorderDivider: Color @Composable @ReadOnlyComposable get() = BorderLilac
val BorderHighlight: Color @Composable @ReadOnlyComposable get() = BorderLilacStrong
val DarkBorder: Color @Composable @ReadOnlyComposable get() = BorderLilac
val AmberWarning = AmberWarm
val BlueAccent = InfoAccent
val GymInkOnLight = InkWhite

// Third-party brand & hardware plate visualization colors
val GoogleBrandBlue = Color(0xFF4285F4)
val GoogleBrandRed = Color(0xFFEA4335)
val GoogleBrandYellow = Color(0xFFFBBC05)
val GoogleBrandGreen = Color(0xFF34A853)

val BarbellShaftColor = Color(0xFF64748B)
val BarbellCollarColor = Color(0xFF475569)
val BarbellSleeveColor = Color(0xFF94A3B8)
val BarbellStrokeScrim = Color(0x400F172A)
val LightPlateHexColor = 0xFFF8FAFC
