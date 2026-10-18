package com.aistudio.pramanix.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Calm Intelligent Dialogue - Design System Tokens
val SurfaceFloor = Color(0xFF121316)
val SurfaceContainerLowest = Color(0xFF0D0E11)
val SurfaceContainerLow = Color(0xFF1B1B1F)
val SurfaceContainer = Color(0xFF1F1F23)
val SurfaceContainerHigh = Color(0xFF292A2D)
val SurfaceContainerHighest = Color(0xFF343538)

val PrimaryCyan = Color(0xFF4CD7F6)
val PrimaryCyanDark = Color(0xFF003640)
val PrimaryCyanContainer = Color(0xFF06B6D4)

val SecondaryLavender = Color(0xFFC0C1FF)
val SecondaryLavenderDark = Color(0xFF1000A9)
val SecondaryContainer = Color(0xFF3131C0)

val TertiaryAmber = Color(0xFFFFB873)
val TertiaryAmberDark = Color(0xFF4B2800)
val TertiaryContainer = Color(0xFFE89337)

val ErrorRed = Color(0xFFFFB4AB)
val ErrorContainer = Color(0xFF93000A)

val OutlineMuted = Color(0xFF869397)
val OutlineVariant = Color(0xFF3D494C)
val HairlineBorder = Color(0x17FFFFFF)

val TextOnSurface = Color(0xFFE3E2E6)
val TextOnSurfaceVariant = Color(0xFFBCC9CD)
val TextOutline = Color(0xFF869397)

// Backward compatible aliases
val BackgroundDark = SurfaceFloor
val SurfaceDark = SurfaceContainerLow
val SurfaceDarkSubtle = SurfaceContainer
val SurfaceDarkElevated = SurfaceContainerHigh
val BorderDark = OutlineVariant

val PrimaryIndigo = PrimaryCyan
val AccentCyan = PrimaryCyan
val AccentEmerald = Color(0xFF34D399)
val AccentAmber = TertiaryAmber
val AccentRose = ErrorRed

val TextPrimary = TextOnSurface
val TextSecondary = TextOnSurfaceVariant
val TextMuted = TextOutline

// Signature Luminescent Gradient
val SignatureGradient = Brush.linearGradient(
    colors = listOf(PrimaryCyanContainer, SecondaryLavender)
)
val CyanIndigoGradient = Brush.linearGradient(
    colors = listOf(PrimaryCyan, SecondaryLavender)
)
