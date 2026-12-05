package com.shritechkit.magiccoloring.ui.theme

import androidx.compose.ui.graphics.Color

// Core Magic Coloring Pastel & Vibrant Palette
val MagicPurple = Color(0xFF9275F7)
val MagicPurpleDark = Color(0xFF6B4CE0)
val MagicPurpleSoft = Color(0xFFEDE8FF)

val SkyBlue = Color(0xFF79C9F5)
val SkyBlueDark = Color(0xFF2B97D8)
val SkyBlueSoft = Color(0xFFE3F4FE)

val SoftPink = Color(0xFFFFB5D2)
val SoftPinkDark = Color(0xFFE85C96)
val SoftPinkSoft = Color(0xFFFFEDF4)

val SunshineYellow = Color(0xFFFFD76D)
val SunshineYellowDark = Color(0xFFD99B00)
val SunshineYellowSoft = Color(0xFFFFF6D9)

val MintGreen = Color(0xFFA7EAC7)
val MintGreenDark = Color(0xFF2FA36B)
val MintGreenSoft = Color(0xFFE6FAEF)

val CreamBackground = Color(0xFFFFF9F2)
val WarmSurface = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFF6EFE7)
val PlumText = Color(0xFF39344B)
val PlumTextSecondary = Color(0xFF6D6585)
val SoftOutline = Color(0xFFE6DCF2)

// Kid-friendly Coloring Palette Colors (10 core + extended)
val PaletteRed = Color(0xFFFF5252)
val PaletteOrange = Color(0xFFFF9838)
val PaletteYellow = Color(0xFFFFDD40)
val PaletteGreen = Color(0xFF4CD97B)
val PaletteBlue = Color(0xFF47B5FF)
val PalettePurple = Color(0xFF9275F7)
val PalettePink = Color(0xFFFF7EB6)
val PaletteBrown = Color(0xFF9C6644)
val PaletteBlack = Color(0xFF2D283A)
val PaletteWhite = Color(0xFFFFFFFF)

// Extended Rainbow & Pastel Swatches
val PaletteCoral = Color(0xFFFF7675)
val PalettePeach = Color(0xFFFFBE98)
val PaletteMint = Color(0xFF7BED9F)
val PaletteTeal = Color(0xFF1ABC9C)
val PaletteIndigo = Color(0xFF5352ED)
val PaletteLavender = Color(0xFFD2B4DE)
val PaletteGold = Color(0xFFF9CA24)
val PaletteSky = Color(0xFF70A1FF)
val PaletteMagenta = Color(0xFFE056FD)
val PaletteLime = Color(0xFFBADC58)
val PaletteGray = Color(0xFFA4B0BE)
val PaletteNavy = Color(0xFF30336B)

val CoreColorPalette: List<Pair<String, Color>> = listOf(
    "Red" to PaletteRed,
    "Orange" to PaletteOrange,
    "Yellow" to PaletteYellow,
    "Green" to PaletteGreen,
    "Blue" to PaletteBlue,
    "Purple" to PalettePurple,
    "Pink" to PalettePink,
    "Brown" to PaletteBrown,
    "Black" to PaletteBlack,
    "White" to PaletteWhite
)

val ExtendedColorPalette: List<Pair<String, Color>> = CoreColorPalette + listOf(
    "Coral" to PaletteCoral,
    "Peach" to PalettePeach,
    "Gold" to PaletteGold,
    "Lime" to PaletteLime,
    "Mint" to PaletteMint,
    "Teal" to PaletteTeal,
    "Sky" to PaletteSky,
    "Indigo" to PaletteIndigo,
    "Lavender" to PaletteLavender,
    "Magenta" to PaletteMagenta,
    "Navy" to PaletteNavy,
    "Gray" to PaletteGray
)
