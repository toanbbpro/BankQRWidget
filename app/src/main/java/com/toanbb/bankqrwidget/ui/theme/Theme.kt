package com.toanbb.bankqrwidget.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.toanbb.bankqrwidget.domain.model.AppLanguage
import com.toanbb.bankqrwidget.domain.model.AppThemeMode
import com.toanbb.bankqrwidget.ui.i18n.AppStringsResolver
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings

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
    val nameVi: String,
    val nameEn: String,
    val hex: Long
) {
    fun localizedName(isVietnamese: Boolean): String = if (isVietnamese) nameVi else nameEn
}

val NamedColorPresets: List<NamedColorPreset> = listOf(
    NamedColorPreset("Xanh đêm", "Midnight", 0xFF101828L),
    NamedColorPreset("Xám đá", "Slate", 0xFF1E293BL),
    NamedColorPreset("Xanh dương", "Royal Blue", 0xFF1D4ED8L),
    NamedColorPreset("Xanh ngọc", "Teal", 0xFF0F766EL),
    NamedColorPreset("Tím đậm", "Violet", 0xFF7C3AEDL),
    NamedColorPreset("Đỏ rượu", "Crimson", 0xFFBE123CL),
    NamedColorPreset("Cam đất", "Terracotta", 0xFFC2410CL),
    NamedColorPreset("Trắng", "White", 0xFFFFFFFFL),
    NamedColorPreset("Xám sáng", "Light Gray", 0xFFF1F5F9L),
    NamedColorPreset("Đen mực", "Ink Black", 0xFF0F172AL)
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
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.SYSTEM,
    syncSystemBars: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (syncSystemBars && !view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    val strings = AppStringsResolver.resolve(language)

    CompositionLocalProvider(LocalAppStrings provides strings) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            content = content
        )
    }
}
