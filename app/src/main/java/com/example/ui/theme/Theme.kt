package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = SafetyAmber,
    onPrimary = Color(0xFF1A1102),
    primaryContainer = SafetyAmberContainer,
    onPrimaryContainer = SafetyAmberLight,
    secondary = BlueprintCyan,
    onSecondary = Color(0xFF06202F),
    secondaryContainer = BlueprintCyanContainer,
    onSecondaryContainer = BlueprintCyanLight,
    tertiary = CoolantEmerald,
    onTertiary = Color(0xFF03281A),
    tertiaryContainer = CoolantEmeraldContainer,
    onTertiaryContainer = CoolantEmeraldLight,
    background = SlateBgDark,
    onBackground = CrispOffWhite,
    surface = SteelSurfaceDark,
    onSurface = CrispOffWhite,
    surfaceVariant = SteelSurfaceVariantDark,
    onSurfaceVariant = MutedSteelText,
    surfaceContainerHigh = SteelSurfaceHighDark,
    outline = OutlineSteelDark,
    outlineVariant = OutlineSubtleDark,
    error = AlertRedDark,
    onError = Color(0xFF2D0707),
)

private val BlueprintLightColorScheme = lightColorScheme(
    primary = AmberDark,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = AmberTextDark,
    secondary = BlueprintBlue,
    onSecondary = Color.White,
    secondaryContainer = BlueprintBlueContainer,
    onSecondaryContainer = BlueprintBlueDarkText,
    tertiary = EmeraldDark,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = Color(0xFF022C22),
    background = BlueprintPaperLight,
    onBackground = InkSlate,
    surface = SurfaceWhiteLight,
    onSurface = InkSlate,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SecondaryInk,
    surfaceContainerHigh = SurfaceHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineSubtleLight,
    error = AlertRedLight,
    onError = Color.White,
)

private val IndustrialShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SlesarRefTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) IndustrialDarkColorScheme else BlueprintLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = IndustrialShapes,
        content = content,
    )
}
