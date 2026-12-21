package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.WidgetConfig

enum class WidgetPresetId {
    MINIMAL_TRANSPARENT,
    FROSTED_DARK,
    CLEAN_LIGHT,
    BANK_BRAND
}

object WidgetStylePresets {
    fun applyPreset(
        target: WidgetConfig,
        preset: WidgetPresetId,
        brandColorHex: Long? = null
    ): WidgetConfig {
        val updated = when (preset) {
            WidgetPresetId.MINIMAL_TRANSPARENT -> target.copy(
                backgroundAlpha = 0f,
                cornerRadiusDp = 24,
                showHeader = false,
                showBankName = false,
                showAccountLabel = false,
                showQrBadge = true,
                iconSizeDp = 44,
                autoAdaptTheme = false
            )
            WidgetPresetId.FROSTED_DARK -> target.copy(
                backgroundColor = 0xFF101828L,
                slotColor = 0xFF1D2939L,
                textColor = 0xFFFFFFFFL,
                accentColor = 0xFF38BDF8L,
                backgroundAlpha = 0.72f,
                cornerRadiusDp = 24,
                showAccountLabel = true,
                showBankName = true,
                showQrBadge = true,
                iconSizeDp = 22,
                autoAdaptTheme = false
            )
            WidgetPresetId.CLEAN_LIGHT -> target.copy(
                backgroundColor = 0xFFF8FAFC,
                slotColor = 0xFFFFFFFFL,
                textColor = 0xFF0F172A,
                accentColor = 0xFF2563EB,
                backgroundAlpha = 0.96f,
                cornerRadiusDp = 20,
                showAccountLabel = true,
                showBankName = true,
                showQrBadge = true,
                iconSizeDp = 22,
                autoAdaptTheme = true,
                darkBackgroundColor = 0xFF101828L,
                darkSlotColor = 0xFF1D2939L,
                darkTextColor = 0xFFFFFFFFL
            )
            WidgetPresetId.BANK_BRAND -> {
                val brand = brandColorHex ?: target.accentColor
                target.copy(
                    backgroundColor = 0xFF0F172AL,
                    slotColor = brand,
                    textColor = 0xFFFFFFFFL,
                    accentColor = brand,
                    backgroundAlpha = 0.94f,
                    cornerRadiusDp = 20,
                    showAccountLabel = true,
                    showBankName = true,
                    showQrBadge = true,
                    iconSizeDp = 24,
                    autoAdaptTheme = false
                )
            }
        }
        return WidgetConfigResolver.sanitize(updated)
    }

    fun copyStyle(source: WidgetConfig, target: WidgetConfig): WidgetConfig {
        val copied = target.copy(
            showHeader = source.showHeader,
            backgroundColor = source.backgroundColor,
            textColor = source.textColor,
            accentColor = source.accentColor,
            slotColor = source.slotColor,
            backgroundAlpha = source.backgroundAlpha,
            cornerRadiusDp = source.cornerRadiusDp,
            showBankName = source.showBankName,
            showAccountLabel = source.showAccountLabel,
            showQrBadge = source.showQrBadge,
            iconSizeDp = source.iconSizeDp,
            autoAdaptTheme = source.autoAdaptTheme,
            darkBackgroundColor = source.darkBackgroundColor,
            darkSlotColor = source.darkSlotColor,
            darkTextColor = source.darkTextColor
        )
        return WidgetConfigResolver.sanitize(copied)
    }
}
