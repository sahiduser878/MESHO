package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MesgoLightColorScheme = lightColorScheme(
    primary = OceanBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = SkyMist,
    onPrimaryContainer = SapphirePrimary,
    secondary = CyanAccent,
    onSecondary = SapphireDeep,
    secondaryContainer = CyanSoft,
    onSecondaryContainer = SapphireDeep,
    tertiary = GoldReward,
    onTertiary = SapphireDeep,
    background = SurfaceIce,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SkyMist,
    onSurfaceVariant = TextSecondary,
    outline = OutlineMist,
    error = DangerRose,
    onError = SurfaceWhite,
    errorContainer = DangerSoft,
    onErrorContainer = DangerRose
)

val MesgoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MesgoTaskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MesgoLightColorScheme,
        typography = MesgoTypography,
        shapes = MesgoShapes,
        content = content
    )
}
