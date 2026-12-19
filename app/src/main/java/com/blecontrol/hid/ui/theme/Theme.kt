package com.blecontrol.hid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object BleColors {
    val Background = Color(0xFF090E1A)
    val Surface = Color(0xFF111827)
    val SurfaceElevated = Color(0xFF192338)
    val SurfaceCard = Color(0xFF1E293B)
    val Border = Color(0xFF2B3A55)
    val Accent = Color(0xFF38BDF8)
    val AccentDim = Color(0xFF0C4A6E)
    val Secondary = Color(0xFF818CF8)
    val Connected = Color(0xFF22C55E)
    val Connecting = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
}

private val BleDarkColorScheme = darkColorScheme(
    primary = BleColors.Accent,
    onPrimary = Color(0xFF04131E),
    primaryContainer = BleColors.AccentDim,
    onPrimaryContainer = BleColors.TextPrimary,
    secondary = BleColors.Secondary,
    onSecondary = Color(0xFF0F172A),
    background = BleColors.Background,
    onBackground = BleColors.TextPrimary,
    surface = BleColors.Surface,
    onSurface = BleColors.TextPrimary,
    surfaceVariant = BleColors.SurfaceCard,
    onSurfaceVariant = BleColors.TextSecondary,
    outline = BleColors.Border,
    error = BleColors.Danger
)

private val BleTypography = Typography(
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun BleControlTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BleDarkColorScheme,
        typography = BleTypography,
        content = content
    )
}
