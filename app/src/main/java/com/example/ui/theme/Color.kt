package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Accent - Pinkish Glossy Purple with high-contrast depths
val GlossyPurple = Color(0xFFC800FF)
val GlossyPurpleLight = Color(0xFFDF57FF)
val GlossyPurpleDark = Color(0xFF8A00B8)
val GlossyPurpleDeep = Color(0xFF600085)
val GlossyPurpleContrast = Color(0xFF4A0066) // Ultra-high contrast for text/icons on soft purple
val GlossyPurpleSurface = Color(0xFFF6E7FF)
val GlossyPurpleBorder = Color(0xFFE2AFFF)

// Multi-depth Glossy Purple Gradients for headers and high-contrast hero surfaces
val GlossyHeaderGradient = Brush.verticalGradient(
  listOf(Color(0xFF5E0085), Color(0xFFA600DB), Color(0xFFC800FF))
)

val GlossyButtonGradient = Brush.horizontalGradient(
  listOf(Color(0xFF8C00BD), Color(0xFFC800FF), Color(0xFFDB3DFF))
)

val GlossyCardGradient = Brush.verticalGradient(
  listOf(Color(0xFFFFFFFF), Color(0xFFFAF2FF))
)

// Action / Highlights - Electric Orange (#FF3503)
val ElectricOrange = Color(0xFFFF3503)
val ElectricOrangeLight = Color(0xFFFF6E42)
val ElectricOrangeDark = Color(0xFFD42800)
val ElectricOrangeSurface = Color(0xFFFFF1ED)

// Base Background & Surfaces
val PureWhite = Color(0xFFFFFFFF)
val SoftSurface = Color(0xFFFAFAFA)
val SurfaceBorder = Color(0xFFF1F5F9)
val CardBorder = Color(0xFFE2E8F0)
val SurfaceMuted = Color(0xFFF8FAFC)

// Typography - Bold Black / Deep Obsidian (#0F172A)
val DeepObsidian = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)
val TextLight = Color(0xFF94A3B8)
val TextSecondary = Color(0xFF64748B)

// Status & Sky-Corridor Drone Telemetry
val SkyCorridorCyan = Color(0xFF00E5FF)
val DroneTeal = Color(0xFF00E5FF)
val DroneGlow = Color(0x3300E5FF)
val SuccessGreen = Color(0xFF10B981)
val SuccessGreenSurface = Color(0xFFECFDF5)
val WarningAmber = Color(0xFFF59E0B)
val ErrorRed = Color(0xFFEF4444)
val ErrorRedSurface = Color(0xFFFEF2F2)

// Theme compatibility aliases
val QuickMartPurple = GlossyPurple
val QuickMartOrange = ElectricOrange
val QuickMartOrangeLight = ElectricOrangeLight
val QuickMartOrangeDark = ElectricOrangeDark
val QuickMartOrangeSurface = ElectricOrangeSurface
val QuickMartBlue = GlossyPurple
val QuickMartBlueLight = GlossyPurpleLight
val QuickMartBlueDark = GlossyPurpleDark
val QuickMartBlueSurface = GlossyPurpleSurface
val QuickMartLime = Color(0xFFA3E635)
val CreamyBackground = PureWhite
val PureWhiteCard = PureWhite

// True Glossy Pitch Black OLED Palette
val PitchBlackOled = Color(0xFF000000) // 100% True OLED pitch black
val GlossyPitchCard = Color(0xFF0A0A0E) // Glossy obsidian surface
val GlossyPitchCardTop = Color(0xFF14141E) // Top specular gloss sheen
val GlossyPitchSurface = Color(0xFF0F0F16) // Elevated pitch black surface
val GlossyPitchBorder = Color(0xFF262638) // High-sheen specular edge
val GlossyPitchBorderHighlight = Color(0xFF383850)
val GlossyPitchBorderGlow = Color(0x33C800FF)
val GlossyPitchFieldBg = Color(0xFF0E0E14)
val GlossyPitchMuted = Color(0xFF181824)

// Glossy Dark Mode Gradients
val GlossyPitchCardGradient = Brush.verticalGradient(
  listOf(GlossyPitchCardTop, GlossyPitchCard)
)

val GlossyDarkHeaderGradient = Brush.verticalGradient(
  listOf(Color(0xFF2E0042), Color(0xFF13001C), Color(0xFF000000))
)

// Aliases mapped to true pitch black for OLED dark mode
val PitchBlack = PitchBlackOled
val PitchBlackSoft = GlossyPitchCard

//made by Kshitij mishra 
//All rights reserved 

