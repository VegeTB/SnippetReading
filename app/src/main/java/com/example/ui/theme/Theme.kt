package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EditorialLightColorScheme = lightColorScheme(
    primary = RacingGreen,
    onPrimary = CardSurface,
    primaryContainer = RacingGreenSoft,
    onPrimaryContainer = RacingGreenDark,
    secondary = RacingGreenMuted,
    onSecondary = CardSurface,
    secondaryContainer = PaperMuted,
    onSecondaryContainer = InkPrimary,
    tertiary = TrapOchre,
    onTertiary = CardSurface,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = AmberText,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = PaperMuted,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorderStrong,
    outlineVariant = HairlineBorder,
    error = WrongCrimson,
    onError = CardSurface,
    errorContainer = WrongCrimsonSoft,
    onErrorContainer = WrongCrimson
)

val EditorialShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SnippetReadTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EditorialLightColorScheme,
        typography = EditorialTypography,
        shapes = EditorialShapes,
        content = content
    )
}
