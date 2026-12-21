package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.model.WidgetSlot

data class ResolvedWidgetColors(
    val backgroundColor: Long,
    val slotColor: Long,
    val textColor: Long
)

data class ResolvedSlot(
    val slotIndex: Int,
    val account: BankAccount?,
    val label: String,
    val subtitle: String,
    val isAssigned: Boolean
)

object WidgetConfigResolver {
    const val MIN_ALPHA = 0.0f
    const val MAX_ALPHA = 1.0f
    const val MIN_CORNER_RADIUS_DP = 0
    const val MAX_CORNER_RADIUS_DP = 50
    const val MIN_ICON_SIZE_DP = 12
    const val MAX_ICON_SIZE_DP = 56
    const val DEFAULT_ICON_SIZE_DP = WidgetConfig.DEFAULT_ICON_SIZE_DP

    fun sanitize(config: WidgetConfig): WidgetConfig {
        val normalizedSlots = List(config.size.slotCount) { index ->
            val existing = config.slots.firstOrNull { it.slotIndex == index }
            existing?.copy(
                customLabel = existing.customLabel?.trim()?.takeIf { it.isNotEmpty() }
            ) ?: WidgetSlot(slotIndex = index)
        }
        return config.copy(
            name = config.name.trim().ifEmpty { "BankQR" },
            backgroundAlpha = config.backgroundAlpha.coerceIn(MIN_ALPHA, MAX_ALPHA),
            cornerRadiusDp = config.cornerRadiusDp.coerceIn(MIN_CORNER_RADIUS_DP, MAX_CORNER_RADIUS_DP),
            iconSizeDp = config.iconSizeDp.coerceIn(MIN_ICON_SIZE_DP, MAX_ICON_SIZE_DP),
            showDirectQr = config.showDirectQr && config.size == WidgetSize.SIZE_2X2,
            slots = normalizedSlots
        )
    }

    fun resolveColors(config: WidgetConfig, isNightMode: Boolean): ResolvedWidgetColors {
        return if (config.autoAdaptTheme && isNightMode) {
            ResolvedWidgetColors(
                backgroundColor = config.darkBackgroundColor,
                slotColor = config.darkSlotColor,
                textColor = config.darkTextColor
            )
        } else {
            ResolvedWidgetColors(
                backgroundColor = config.backgroundColor,
                slotColor = config.slotColor,
                textColor = config.textColor
            )
        }
    }

    fun resolveSlots(
        config: WidgetConfig,
        accounts: List<BankAccount>,
        unassignedLabel: String = "Chưa gán",
        unassignedSubtitle: String = "Chạm để cài đặt",
        savedImageSubtitle: String = "Ảnh QR",
        scannedQrSubtitle: String = "Mã QR",
        bankShortNameLookup: (String) -> String?
    ): List<ResolvedSlot> {
        val accountMap = accounts.associateBy { it.id }
        val sanitized = sanitize(config)

        return sanitized.slots.map { slot ->
            val account = slot.accountId?.let { accountMap[it] }
            if (account == null) {
                ResolvedSlot(
                    slotIndex = slot.slotIndex,
                    account = null,
                    label = unassignedLabel,
                    subtitle = unassignedSubtitle,
                    isAssigned = false
                )
            } else {
                val effectiveLabel = slot.customLabel?.takeIf { it.isNotBlank() } ?: account.displayName
                val subtitle = when (val source = account.source) {
                    is QrSource.BankAccount -> bankShortNameLookup(source.bankBin) ?: "VietQR"
                    is QrSource.SavedImage -> savedImageSubtitle
                    is QrSource.RawPayload -> source.bankBin?.let(bankShortNameLookup) ?: scannedQrSubtitle
                }
                ResolvedSlot(
                    slotIndex = slot.slotIndex,
                    account = account,
                    label = effectiveLabel,
                    subtitle = subtitle,
                    isAssigned = true
                )
            }
        }
    }

    fun applyAlpha(colorHex: Long, alpha: Float): Int {
        val clamped = alpha.coerceIn(MIN_ALPHA, MAX_ALPHA)
        val alphaByte = (clamped * 255f).toInt() and 0xFF
        val rgb = (colorHex and 0x00FFFFFFL).toInt()
        return (alphaByte shl 24) or rgb
    }
}
