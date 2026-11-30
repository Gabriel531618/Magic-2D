package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RainbowWizardColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = CavernDeep,
    secondary = ArcaneGold,
    onSecondary = CavernDeep,
    tertiary = SkyCrystal,
    onTertiary = CavernDeep,
    background = CavernDeep,
    onBackground = TextLight,
    surface = CavernMid,
    onSurface = TextLight,
    surfaceVariant = CavernSurface,
    onSurfaceVariant = TextMint,
    error = DangerRed,
    onError = TextLight
)

@Composable
fun RainbowWizardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RainbowWizardColorScheme,
        typography = AppTypography,
        content = content
    )
}
