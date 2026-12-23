package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorDeepGoldContainer = androidx.compose.ui.graphics.Color(0xFF3E3011)

private val DarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = EmeraldMidnight,
    primaryContainer = ColorDeepGoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = MintAccent,
    onSecondary = EmeraldMidnight,
    secondaryContainer = EmeraldSurfaceHighest,
    onSecondaryContainer = IvoryText,
    tertiary = LanternAmber,
    onTertiary = EmeraldMidnight,
    background = EmeraldMidnight,
    onBackground = IvoryText,
    surface = EmeraldSurface,
    onSurface = IvoryText,
    surfaceVariant = EmeraldSurfaceHigh,
    onSurfaceVariant = IvoryMuted,
    outline = EmeraldBorder,
    outlineVariant = EmeraldSurfaceHighest,
    error = SoftRose,
    onError = EmeraldMidnight,
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalEmerald,
    onPrimary = ParchmentSurface,
    primaryContainer = RoyalEmeraldSoft,
    onPrimaryContainer = RoyalEmeraldDeep,
    secondary = GoldLightPrimary,
    onSecondary = ParchmentSurface,
    secondaryContainer = GoldLightContainer,
    onSecondaryContainer = InkDark,
    tertiary = LanternAmber,
    onTertiary = ParchmentSurface,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = InkMuted,
    outline = ParchmentBorder,
    outlineVariant = ParchmentSurfaceHighest,
    error = ErrorCoral,
    onError = ParchmentSurface,
)

val NooraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun NooraRamadanTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NooraTypography,
        shapes = NooraShapes,
        content = content,
    )
}
