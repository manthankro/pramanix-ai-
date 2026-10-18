package com.aistudio.pramanix.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CalmIntelligentColorScheme = darkColorScheme(
    primary = PrimaryCyan,
    onPrimary = PrimaryCyanDark,
    primaryContainer = PrimaryCyanContainer,
    onPrimaryContainer = PrimaryCyanDark,
    secondary = SecondaryLavender,
    onSecondary = SecondaryLavenderDark,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = SecondaryLavender,
    tertiary = TertiaryAmber,
    onTertiary = TertiaryAmberDark,
    tertiaryContainer = TertiaryContainer,
    background = SurfaceFloor,
    onBackground = TextOnSurface,
    surface = SurfaceContainerLow,
    onSurface = TextOnSurface,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = TextOnSurfaceVariant,
    outline = OutlineMuted,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    errorContainer = ErrorContainer
)

@Composable
fun PramanixTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CalmIntelligentColorScheme,
        typography = Typography,
        content = content
    )
}
