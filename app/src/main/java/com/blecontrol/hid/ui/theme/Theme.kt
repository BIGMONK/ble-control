package com.blecontrol.hid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeMode(val label: String) {
    DARK_SLATE("深邃蓝灰"),
    AMOLED_BLACK("纯黑省电"),
    LIGHT("浅色办公")
}

@Immutable
data class BleColorPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceCard: Color,
    val border: Color,
    val accent: Color,
    val accentDim: Color,
    val secondary: Color,
    val connected: Color,
    val connecting: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

private val DarkSlatePalette = BleColorPalette(
    isDark = true,
    background = Color(0xFF090E1A),
    surface = Color(0xFF111827),
    surfaceElevated = Color(0xFF192338),
    surfaceCard = Color(0xFF1E293B),
    border = Color(0xFF2B3A55),
    accent = Color(0xFF38BDF8),
    accentDim = Color(0xFF0C4A6E),
    secondary = Color(0xFF818CF8),
    connected = Color(0xFF22C55E),
    connecting = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8)
)

private val AmoledBlackPalette = BleColorPalette(
    isDark = true,
    background = Color(0xFF000000),
    surface = Color(0xFF07090D),
    surfaceElevated = Color(0xFF10131A),
    surfaceCard = Color(0xFF161A23),
    border = Color(0xFF242B38),
    accent = Color(0xFF38BDF8),
    accentDim = Color(0xFF082F49),
    secondary = Color(0xFF818CF8),
    connected = Color(0xFF22C55E),
    connecting = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8)
)

private val LightOfficePalette = BleColorPalette(
    isDark = false,
    background = Color(0xFFF1F5F9),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceCard = Color(0xFFE2E8F0),
    border = Color(0xFFCBD5E1),
    accent = Color(0xFF0284C7),
    accentDim = Color(0xFFE0F2FE),
    secondary = Color(0xFF4F46E5),
    connected = Color(0xFF16A34A),
    connecting = Color(0xFFD97706),
    danger = Color(0xFFDC2626),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569)
)

val LocalBleColors = staticCompositionLocalOf { DarkSlatePalette }

object BleColors {
    val Background: Color @Composable get() = LocalBleColors.current.background
    val Surface: Color @Composable get() = LocalBleColors.current.surface
    val SurfaceElevated: Color @Composable get() = LocalBleColors.current.surfaceElevated
    val SurfaceCard: Color @Composable get() = LocalBleColors.current.surfaceCard
    val Border: Color @Composable get() = LocalBleColors.current.border
    val Accent: Color @Composable get() = LocalBleColors.current.accent
    val AccentDim: Color @Composable get() = LocalBleColors.current.accentDim
    val Secondary: Color @Composable get() = LocalBleColors.current.secondary
    val Connected: Color @Composable get() = LocalBleColors.current.connected
    val Connecting: Color @Composable get() = LocalBleColors.current.connecting
    val Danger: Color @Composable get() = LocalBleColors.current.danger
    val TextPrimary: Color @Composable get() = LocalBleColors.current.textPrimary
    val TextSecondary: Color @Composable get() = LocalBleColors.current.textSecondary
}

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
fun BleControlTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK_SLATE,
    content: @Composable () -> Unit
) {
    val palette = when (themeMode) {
        AppThemeMode.DARK_SLATE -> DarkSlatePalette
        AppThemeMode.AMOLED_BLACK -> AmoledBlackPalette
        AppThemeMode.LIGHT -> LightOfficePalette
    }

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF04131E),
            primaryContainer = palette.accentDim,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondary,
            onSecondary = Color(0xFF0F172A),
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceCard,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.accentDim,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.secondary,
            onSecondary = Color.White,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceCard,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger
        )
    }

    CompositionLocalProvider(LocalBleColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BleTypography,
            content = content
        )
    }
}
