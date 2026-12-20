package com.toanbb.bankqrwidget.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object BankQrTokens {
    val QrPaperBackground = Color(0xFFFFFFFF)
    val QrPaperTextPrimary = Color(0xFF0F172A)
    val QrPaperTextSecondary = Color(0xFF475569)
    val QrPaperAccent = Color(0xFF1D4ED8)
    val QrPaperError = Color(0xFFB91C1C)
    val ScannerFrame = Color(0xFF60A5FA)
    val OverlayScrim = Color(0x99000000)
}

data class NamedColorPreset(
    val name: String,
    val hex: Long
)

val NamedColorPresets: List<NamedColorPreset> = listOf(
    NamedColorPreset("Xanh đêm", 0xFF101828L),
    NamedColorPreset("Xám đá", 0xFF1E293BL),
    NamedColorPreset("Xanh dương", 0xFF1D4ED8L),
    NamedColorPreset("Xanh ngọc", 0xFF0F766EL),
    NamedColorPreset("Tím đậm", 0xFF7C3AEDL),
    NamedColorPreset("Đỏ rượu", 0xFFBE123CL),
    NamedColorPreset("Cam đất", 0xFFC2410CL),
    NamedColorPreset("Trắng", 0xFFFFFFFFL),
    NamedColorPreset("Xám sáng", 0xFFF1F5F9L),
    NamedColorPreset("Đen mực", 0xFF0F172AL)
)

val ColorPalettePresets: List<Long> = NamedColorPresets.map { it.hex }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    error = Color(0xFFB91C1C),
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    surfaceVariant = Color(0xFFE2E8F0),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    error = Color(0xFFF87171),
    background = Color(0xFF0B1120),
    surface = Color(0xFF111827),
    surfaceVariant = Color(0xFF1F2937),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFFCBD5E1)
)

private val AppTypography = Typography(
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun BankQrWidgetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
