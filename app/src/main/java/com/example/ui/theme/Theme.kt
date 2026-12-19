package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MansionDarkColorScheme = darkColorScheme(
    primary = AntiqueBrass,
    onPrimary = MidnightAbyss,
    primaryContainer = DeepBronze,
    onPrimaryContainer = WarmParchment,
    secondary = PersianTurquoise,
    onSecondary = MidnightAbyss,
    secondaryContainer = DeepTurquoise,
    onSecondaryContainer = WarmParchment,
    tertiary = RubyWax,
    onTertiary = WarmParchment,
    background = MidnightAbyss,
    onBackground = WarmParchment,
    surface = ObsidianPanel,
    onSurface = WarmParchment,
    surfaceVariant = SlateChamber,
    onSurfaceVariant = MutedParchment,
    outline = SubtleBrassBorder
)

private val MansionShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun GlassMansionTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MansionDarkColorScheme,
        typography = Typography,
        shapes = MansionShapes,
        content = content
    )
}
