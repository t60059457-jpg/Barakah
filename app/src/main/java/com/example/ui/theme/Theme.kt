package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BarakahLightScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = SoftWhite,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = AntiqueGold,
    onSecondary = InkCharcoal,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = Terracotta,
    onTertiary = SoftWhite,
    tertiaryContainer = TerracottaContainerLight,
    onTertiaryContainer = OnTerracottaContainerLight,
    background = ParchmentBg,
    onBackground = InkCharcoal,
    surface = CreamSurface,
    onSurface = InkCharcoal,
    surfaceVariant = WarmVariantLight,
    onSurfaceVariant = InkMutedLight,
    outline = WarmOutlineLight,
    outlineVariant = WarmVariantLight,
    error = ExpenseRed,
    onError = SoftWhite
)

private val BarakahDarkScheme = darkColorScheme(
    primary = ColorSchemeTokens.DarkPrimary,
    onPrimary = EmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = AntiqueGoldBright,
    onSecondary = GoldContainerDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = TerracottaLight,
    onTertiary = TerracottaContainerDark,
    tertiaryContainer = TerracottaContainerDark,
    onTertiaryContainer = OnTerracottaContainerDark,
    background = NightPineBg,
    onBackground = IvoryText,
    surface = NightPineSurface,
    onSurface = IvoryText,
    surfaceVariant = NightPineVariant,
    onSurfaceVariant = IvoryMuted,
    outline = NightOutline,
    outlineVariant = NightPineVariant,
    error = TerracottaLight,
    onError = TerracottaContainerDark
)

private object ColorSchemeTokens {
    val DarkPrimary = androidx.compose.ui.graphics.Color(0xFF72CCA9)
}

val BarakahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BarakahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BarakahDarkScheme else BarakahLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = BarakahShapes,
        content = content
    )
}
