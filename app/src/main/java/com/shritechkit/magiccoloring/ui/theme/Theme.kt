package com.shritechkit.magiccoloring.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MagicColorScheme = lightColorScheme(
    primary = MagicPurple,
    onPrimary = Color.White,
    primaryContainer = MagicPurpleSoft,
    onPrimaryContainer = MagicPurpleDark,
    secondary = SkyBlue,
    onSecondary = PlumText,
    secondaryContainer = SkyBlueSoft,
    onSecondaryContainer = SkyBlueDark,
    tertiary = SoftPink,
    onTertiary = PlumText,
    tertiaryContainer = SoftPinkSoft,
    onTertiaryContainer = SoftPinkDark,
    background = CreamBackground,
    onBackground = PlumText,
    surface = WarmSurface,
    onSurface = PlumText,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = PlumTextSecondary,
    outline = SoftOutline,
    outlineVariant = Color(0xFFF0E8FA),
    error = Color(0xFFE54D4D),
    onError = Color.White
)

private val HighContrastMagicColorScheme = lightColorScheme(
    primary = Color(0xFF4B2AD9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1D8FF),
    onPrimaryContainer = Color(0xFF1F0C75),
    secondary = Color(0xFF006BA6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD0EEFF),
    onSecondaryContainer = Color(0xFF003657),
    tertiary = Color(0xFFB81D63),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD6E8),
    onTertiaryContainer = Color(0xFF5C052C),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF12101A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF12101A),
    surfaceVariant = Color(0xFFECE8F2),
    onSurfaceVariant = Color(0xFF282236),
    outline = Color(0xFF4A425E),
    outlineVariant = Color(0xFF7B7194),
    error = Color(0xFFB71C1C),
    onError = Color.White
)

val MagicShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MagicColoringTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (highContrast) HighContrastMagicColorScheme else MagicColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MagicTypography,
        shapes = MagicShapes,
        content = content
    )
}
