package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Mesgo Task Palette: Deep Sapphire -> Ocean Azure -> Glowing Cyan
val SapphireDeep = Color(0xFF061A40)
val SapphirePrimary = Color(0xFF0A2463)
val RoyalBlue = Color(0xFF0F4C81)
val OceanBlue = Color(0xFF0284C7)
val SkyBlue = Color(0xFF38BDF8)
val SkyMist = Color(0xFFE0F2FE)
val CyanAccent = Color(0xFF22D3EE)
val CyanSoft = Color(0xFFCFFAFE)

// Neutrals & Glassmorphism Surfaces
val SurfaceIce = Color(0xFFF0F6FC)
val SurfaceWhite = Color(0xFFFFFFFF)
val GlassWhite = Color(0xEEFFFFFF)
val GlassWhiteBorder = Color(0x99FFFFFF)
val GlassTintBlue = Color(0x140284C7)
val OutlineMist = Color(0xFFD5E3F0)
val TextPrimary = Color(0xFF0B1F3A)
val TextSecondary = Color(0xFF47607E)
val TextMuted = Color(0xFF7A92AD)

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
