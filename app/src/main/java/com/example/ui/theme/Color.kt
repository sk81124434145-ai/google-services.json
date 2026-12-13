package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian & Pitch Black Surfaces
val ObsidianBlack = Color(0xFF04070F)
val VoidDeep = Color(0xFF070C18)
val GlassSurface = Color(0xFF0D172B)
val GlassSurfaceElevated = Color(0xFF13223F)
val GlassOutline = Color(0xFF1F3C6D)

// Signature Neon Spectrum (Blue, Green, Red, Purple, Gold)
val NeonBlue = Color(0xFF00D4FF)
val HyperCyan = Color(0xFF4CF8FF)
val ElectricCobalt = Color(0xFF1E78FF)
val DeepAzure = Color(0xFF0B3A75)
val NeonGreen = Color(0xFF00FF88)
val NeonRed = Color(0xFFFF2E55)
val NeonPurple = Color(0xFFB347FF)
val NeonGold = Color(0xFFFFD13B)

// Semantic Telemetry & Status Colors
val StatusConnectedBlue = Color(0xFF00D4FF)
val StatusDisconnectedRed = Color(0xFFFF3358)
val StatusVerifiedCyan = Color(0xFF00F5D4)
val StatusWarningAmber = Color(0xFFFFB800)

// 14 Game Platform Accent Hues
val AccentTeraL = Color(0xFF38B6FF)
val AccentManwin = Color(0xFF00FF88)
val AccentYarWin = Color(0xFFB347FF)
val AccentJalwa = Color(0xFF00E5FF)
val AccentBdg = Color(0xFFFF2E55)
val AccentBigMumbai = Color(0xFF3D8BFF)
val AccentNextWin = Color(0xFF18F29A)
val AccentDgWin = Color(0xFFC56BFF)
val AccentDmPlay = Color(0xFF00B8FF)
val AccentRaxiWin = Color(0xFFFF476F)
val AccentClub91 = Color(0xFFFFD13B)
val AccentAndar = Color(0xFF9B5CFF)
val AccentAviator = Color(0xFFFF3358)
val AccentOtherGames = Color(0xFF00F5D4)

// Text Hierarchy
val TextPrimary = Color(0xFFEAF6FF)
val TextSecondary = Color(0xFF98B8D9)
val TextMuted = Color(0xFF5C7CA1)

fun numberAccentColor(digit: Int): Color = when (digit) {
    0, 5 -> NeonPurple
    1, 3, 7, 9 -> NeonGreen
    else -> NeonRed
}

fun numberSecondaryColor(digit: Int): Color? = when (digit) {
    0 -> NeonRed
    5 -> NeonGreen
    else -> null
}

fun numberColorLabel(digit: Int): String = when (digit) {
    0 -> "PURPLE / RED"
    5 -> "PURPLE / GREEN"
    1, 3, 7, 9 -> "NEON GREEN"
    else -> "NEON RED"
}
