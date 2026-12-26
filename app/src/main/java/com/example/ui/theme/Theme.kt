package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ShowgirlStageColors(
    val marqueeGold: Color = MarqueeGold,
    val tangerine: Color = ShowgirlTangerine,
    val spotlightMint: Color = SpotlightMint,
    val cabaretRuby: Color = CabaretRuby,
    val velvetBorder: Color = VelvetBorder,
    val velvetDeep: Color = VelvetMidnight,
    val champagneCream: Color = ChampagneCream,
)

val LocalShowgirlColors = staticCompositionLocalOf { ShowgirlStageColors() }

private val ShowgirlDarkColorScheme = darkColorScheme(
    primary = ShowgirlTangerine,
    onPrimary = VelvetMidnight,
    primaryContainer = Color(0xFF4F2408),
    onPrimaryContainer = ShowgirlTangerineBright,
    secondary = SpotlightMint,
    onSecondary = VelvetMidnight,
    secondaryContainer = SpotlightMintDark,
    onSecondaryContainer = SpotlightMint,
    tertiary = MarqueeGold,
    onTertiary = VelvetMidnight,
    tertiaryContainer = Color(0xFF3E2D06),
    onTertiaryContainer = MarqueeGold,
    background = VelvetMidnight,
    onBackground = ChampagneCream,
    surface = VelvetEmerald,
    onSurface = ChampagneCream,
    surfaceVariant = VelvetJade,
    onSurfaceVariant = ChampagneMuted,
    surfaceContainerLowest = VelvetMidnight,
    surfaceContainerLow = VelvetEmerald,
    surfaceContainer = VelvetJade,
    surfaceContainerHigh = VelvetJadeElevated,
    surfaceContainerHighest = Color(0xFF245245),
    outline = VelvetBorder,
    outlineVariant = MarqueeBorderGold,
    error = CabaretRuby,
    onError = ChampagneCream,
    errorContainer = CabaretRubyDeep,
    onErrorContainer = Color(0xFFFFD9DE),
)

private val ShowgirlShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun ShowgirlTheme(
    content: @Composable () -> Unit,
) {
    val stageColors = ShowgirlStageColors()
    CompositionLocalProvider(LocalShowgirlColors provides stageColors) {
        MaterialTheme(
            colorScheme = ShowgirlDarkColorScheme,
            typography = ShowgirlTypography,
            shapes = ShowgirlShapes,
            content = content,
        )
    }
}
