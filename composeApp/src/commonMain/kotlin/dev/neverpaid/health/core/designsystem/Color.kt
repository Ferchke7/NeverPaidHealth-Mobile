package dev.neverpaid.health.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// "Obsidian Precision" (Dark) & "Clean Paper" (Light) Design System Tokens (DESIGN.html 2.0)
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
    val ctaBg: Color,
    val ctaFg: Color,
    val emeraldInk: Color,
    val emeraldBg: Color,
    val emeraldBorder: Color,
    val amberSubtle: Color,
    val infoAccentLight: Color,
    val crimsonInk: Color,
    val crimsonSubtle: Color,
    val chartNavyBar: Color,
    val violetInk: Color,
    val isDark: Boolean
)

val LightDudaPalette = DudaColorPalette(
    royalCanvas = Color(0xFFFAFAFC),
    royalWell = Color(0xFFF0F1F6),
    surfaceWhite = Color(0xFFFFFFFF),
    surfaceLilac = Color(0xFFF1ECFA),
    surfaceLilacPressed = Color(0xFFE4D9F7),
    borderLilac = Color(0xFFE2E4EC),
    borderLilacStrong = Color(0xFFCFD3E0),
    textPrimary = Color(0xFF15161B),
    textSoft = Color(0xFF343846),
    textSecondary = Color(0xFF5B6072),
    textMuted = Color(0xFF8C91A4),
    ctaBg = Color(0xFF6D39CD),
    ctaFg = Color(0xFFFFFFFF),
    emeraldInk = Color(0xFF067A57),
    emeraldBg = Color(0xFFE7F5EF),
    emeraldBorder = Color(0xFFABD8C5),
    amberSubtle = Color(0xFFFEF3DC),
    infoAccentLight = Color(0xFFE3F2FD),
    crimsonInk = Color(0xFFD92D4B),
    crimsonSubtle = Color(0xFFFDECEF),
    chartNavyBar = Color(0xFF6D39CD),
    violetInk = Color(0xFF6D39CD),
    isDark = false
)

val DarkDudaPalette = DudaColorPalette(
    royalCanvas = Color(0xFF101114),
    royalWell = Color(0xFF22252D),
    surfaceWhite = Color(0xFF181A20),
    surfaceLilac = Color(0xFF242134),
    surfaceLilacPressed = Color(0xFF2F2A45),
    borderLilac = Color(0xFF2C2F38),
    borderLilacStrong = Color(0xFF3B3F4C),
    textPrimary = Color(0xFFF5F6FA),
    textSoft = Color(0xFFD5D8E2),
    textSecondary = Color(0xFF9CA0AE),
    textMuted = Color(0xFF626777),
    ctaBg = Color(0xFFB59AFF),
    ctaFg = Color(0xFF1B1030),
    emeraldInk = Color(0xFF5CE0B2),
    emeraldBg = Color(0xFF142822),
    emeraldBorder = Color(0xFF224D3E),
    amberSubtle = Color(0xFF2B2214),
    infoAccentLight = Color(0xFF182C3C),
    crimsonInk = Color(0xFFFF7A8A),
    crimsonSubtle = Color(0xFF2D181E),
    chartNavyBar = Color(0xFFB59AFF),
    violetInk = Color(0xFFB59AFF),
    isDark = true
)

val LocalDudaColors = staticCompositionLocalOf { LightDudaPalette }

// Dynamic Light/Dark Canvas, Surface, Border & Typography Inks
val RoyalCanvas: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.royalCanvas
val RoyalWell: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.royalWell
val SurfaceWhite: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.surfaceWhite
val SurfaceLilac: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.surfaceLilac
val SurfaceLilacPressed: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.surfaceLilacPressed
val BorderLilac: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.borderLilac
val BorderLilacStrong: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.borderLilacStrong
val CtaBg: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.ctaBg
val CtaFg: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.ctaFg
val EmeraldInk: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.emeraldInk
val CrimsonInk: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.crimsonInk

// Non-Composable static colors safe inside Canvas / DrawScope / enums
val KineticVolt = Color(0xFF6D39CD)
val KineticVoltDark = Color(0xFF5B2DB3)
val KineticCoral = Color(0xFFF59E0B)
val KineticCyan = Color(0xFF5CE0B2)
val KineticAiViolet = Color(0xFFB59AFF)
val KineticCarbonInk = Color(0xFFFFFFFF)

val VioletDeep = Color(0xFF101114)
val VioletRoyal = Color(0xFF181A20)
val VioletPrimary = Color(0xFF6D39CD)
val VioletElectric = Color(0xFFB59AFF)
val VioletSoft = KineticCyan
val VioletGlow = Color(0x226D39CD)
val HeroMuted: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.textSecondary
val InkWhite = Color(0xFFFFFFFF)
val RoyalVioletToolbarHex = "#101114"

// Theme-aware Clean Surfaces (no dark obsidian block in Light Mode!)
val RoyalHeroBrush: Brush
    @Composable @ReadOnlyComposable get() = Brush.linearGradient(
        colors = listOf(LocalDudaColors.current.surfaceWhite, LocalDudaColors.current.royalWell)
    )
val VioletButtonBrush: Brush
    @Composable @ReadOnlyComposable get() = Brush.linearGradient(
        colors = listOf(LocalDudaColors.current.ctaBg, LocalDudaColors.current.ctaBg)
    )
val IndigoCardBrush: Brush
    @Composable @ReadOnlyComposable get() = Brush.linearGradient(
        colors = listOf(LocalDudaColors.current.surfaceWhite, LocalDudaColors.current.royalWell)
    )
val TealCardBrush: Brush
    @Composable @ReadOnlyComposable get() = Brush.linearGradient(
        colors = listOf(LocalDudaColors.current.emeraldBg, LocalDudaColors.current.surfaceWhite)
    )

// Semantic Status & Metric Tokens
val EmeraldSuccess = Color(0xFF5CE0B2)
val EmeraldDark = Color(0xFF067A57)
val EmeraldBg: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.emeraldBg
val EmeraldBorder: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.emeraldBorder

val AmberWarm = KineticCoral
val AmberGold = Color(0xFFFFB454)
val AmberGoldSoft = Color(0xFFFFE0B2)
val AmberDark = Color(0xFFB45309)
val AmberSubtle: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.amberSubtle

val InfoAccent = Color(0xFF38BDF8)
val InfoAccentLight: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.infoAccentLight
val CyanElectric = InfoAccent
val PurpleAccent = KineticAiViolet

val CrimsonRed = Color(0xFFD92D4B)
val CrimsonDark = Color(0xFFB91C3B)
val CrimsonSubtle: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.crimsonSubtle

// Chart Dual-Bar Palette
val ChartNavyBar: Color @Composable @ReadOnlyComposable get() = LocalDudaColors.current.chartNavyBar
val ChartVioletBar = Color(0xFF6D39CD)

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
val AccentLimePressed = KineticVoltDark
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
