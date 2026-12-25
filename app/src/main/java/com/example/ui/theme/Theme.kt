package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EduLegendsDarkColorScheme = darkColorScheme(
    primary = GameOrange,
    onPrimary = InkPrimary,
    primaryContainer = GameOrangeSoft,
    onPrimaryContainer = GameOrangeBright,
    secondary = GameGold,
    onSecondary = SkyBottom,
    secondaryContainer = GameGoldSoft,
    onSecondaryContainer = GameGoldBright,
    tertiary = GameBlue,
    onTertiary = InkPrimary,
    tertiaryContainer = GameBlueSoft,
    onTertiaryContainer = GameBlue,
    background = SkyMid,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = CardCream,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SkyBottom,
    surfaceContainerLow = RailBg,
    surfaceContainer = CardWhite,
    surfaceContainerHigh = CardCream,
    surfaceContainerHighest = CardStroke,
    outline = CardStroke,
    outlineVariant = CardStroke,
    error = GameRed,
    onError = InkPrimary,
    errorContainer = GameRedSoft,
    onErrorContainer = GameRed
)

private val EduLegendsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun EduLegendsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EduLegendsDarkColorScheme,
        typography = Typography,
        shapes = EduLegendsShapes,
        content = content
    )
}
