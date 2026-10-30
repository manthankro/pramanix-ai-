package com.aistudio.pramanix.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Calm Intelligent Dialogue - Design System Tokens
val SurfaceFloor = Color(0xFFF9FBF6)
val SurfaceContainerLowest = Color(0xFFF0F4EB)
val SurfaceContainerLow = Color(0xFFFFFFFF)
val SurfaceContainer = Color(0xFFEDF2E5)
val SurfaceContainerHigh = Color(0xFFE3EBD8)
val SurfaceContainerHighest = Color(0xFFD8E3CA)

val PrimaryCyan = Color(0xFF3C6B48)
val PrimaryCyanDark = Color(0xFFFFFFFF)
val PrimaryCyanContainer = Color(0xFFBDD3A9)

val SecondaryLavender = Color(0xFF7D8E61)
val SecondaryLavenderDark = Color(0xFFFFFFFF)
val SecondaryContainer = Color(0xFFE1E8D1)

val TertiaryAmber = Color(0xFF967343)
val TertiaryAmberDark = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFFF0E5CB)

val ErrorRed = Color(0xFFAC493E)
val ErrorContainer = Color(0xFFF9DDD5)

val OutlineMuted = Color(0xFF6E7F63)
val OutlineVariant = Color(0xFFCFDAC2)
val HairlineBorder = Color(0x223E6337)

val TextOnSurface = Color(0xFF283B2A)
val TextOnSurfaceVariant = Color(0xFF5D7152)
val TextOutline = Color(0xFF6E7F63)

// Backward compatible aliases
val BackgroundDark = SurfaceFloor
val SurfaceDark = SurfaceContainerLow
val SurfaceDarkSubtle = SurfaceContainer
val SurfaceDarkElevated = SurfaceContainerHigh
val BorderDark = OutlineVariant

val PrimaryIndigo = PrimaryCyan
val AccentCyan = PrimaryCyan
val AccentEmerald = Color(0xFF4B7950)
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
