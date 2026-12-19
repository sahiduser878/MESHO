package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary LINKGO Palette: Electric Blue -> Cyan -> Turquoise on Soft Sky Blue
val SapphireDeep = Color(0xFF071E3D)
val SapphirePrimary = Color(0xFF0A2E6E)
val RoyalBlue = Color(0xFF0D52BD)
val OceanBlue = Color(0xFF0D6EFD)
val SkyBlue = Color(0xFF00B4F0)
val SkyMist = Color(0xFFE3F4FF)
val CyanAccent = Color(0xFF00D4FF)
val CyanSoft = Color(0xFFCFFAFE)
val TurquoiseAccent = Color(0xFF14B8A6)
val TurquoiseSoft = Color(0xFFCCFBF1)

// Neutrals & Glassmorphism Surfaces
val SurfaceIce = Color(0xFFEEF7FF)
val SurfaceWhite = Color(0xFFFFFFFF)
val GlassWhite = Color(0xF5FFFFFF)
val GlassWhiteBorder = Color(0xB3FFFFFF)
val GlassTintBlue = Color(0x140D6EFD)
val OutlineMist = Color(0xFFCDE3F7)
val TextPrimary = Color(0xFF071E3D)
val TextSecondary = Color(0xFF426287)
val TextMuted = Color(0xFF7291B0)

// Status & Reward Semantics
val SuccessEmerald = Color(0xFF059669)
val SuccessSoft = Color(0xFFD1FAE5)
val WarningAmber = Color(0xFFD97706)
val WarningSoft = Color(0xFFFEF3C7)
val DangerRose = Color(0xFFE11D48)
val DangerSoft = Color(0xFFFFE4E6)
val GoldReward = Color(0xFFF59E0B)

// Reusable Atmospheric Gradients
val MesgoHeroGradient = Brush.linearGradient(
    colors = listOf(SapphireDeep, SapphirePrimary, OceanBlue)
)

val MesgoAccentGradient = Brush.horizontalGradient(
    colors = listOf(OceanBlue, SkyBlue, CyanAccent)
)

val MesgoScreenBackdrop = Brush.verticalGradient(
    colors = listOf(SapphirePrimary, OceanBlue, SurfaceIce, SurfaceIce)
)
