package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.BankAccount

enum class LockScreenOem {
    SAMSUNG,
    HONOR,
    OPPO,
    PIXEL_ANDROID16,
    OTHER
}

enum class LockScreenStrategy {
    REAL_WIDGET_LOCKSTAR,
    REAL_WIDGET_HUB,
    CUSTOM_LOCK_CARD
}

data class LockScreenAdvice(
    val oem: LockScreenOem,
    val recommendedStrategy: LockScreenStrategy,
    val supportsNativeRealWidget: Boolean
)

object LockScreenResolver {
    const val MAX_CARD_SLOTS = 2

    fun detectOemAdvice(manufacturer: String, sdkInt: Int): LockScreenAdvice {
        val normalized = manufacturer.trim().lowercase()
        return when {
            normalized.contains("samsung") -> LockScreenAdvice(
                oem = LockScreenOem.SAMSUNG,
                recommendedStrategy = LockScreenStrategy.REAL_WIDGET_LOCKSTAR,
                supportsNativeRealWidget = true
            )
            normalized.contains("honor") -> LockScreenAdvice(
                oem = LockScreenOem.HONOR,
                recommendedStrategy = LockScreenStrategy.CUSTOM_LOCK_CARD,
                supportsNativeRealWidget = false
            )
            normalized.contains("oppo") ||
                normalized.contains("oneplus") ||
                normalized.contains("realme") -> LockScreenAdvice(
                oem = LockScreenOem.OPPO,
                recommendedStrategy = LockScreenStrategy.CUSTOM_LOCK_CARD,
                supportsNativeRealWidget = false
            )
            normalized.contains("google") && sdkInt >= 36 -> LockScreenAdvice(
                oem = LockScreenOem.PIXEL_ANDROID16,
                recommendedStrategy = LockScreenStrategy.REAL_WIDGET_HUB,
                supportsNativeRealWidget = true
            )
            else -> LockScreenAdvice(
                oem = LockScreenOem.OTHER,
                recommendedStrategy = LockScreenStrategy.CUSTOM_LOCK_CARD,
                supportsNativeRealWidget = false
            )
        }
    }

    fun resolveCardAccounts(
        configuredIds: List<String>,
        accounts: List<BankAccount>,
        maxSlots: Int = MAX_CARD_SLOTS
    ): List<BankAccount> {
        if (accounts.isEmpty() || maxSlots <= 0) return emptyList()
        val accountById = accounts.associateBy { it.id }
        val selected = configuredIds
            .distinct()
            .mapNotNull { accountById[it] }
            .take(maxSlots)
        return selected.ifEmpty { accounts.take(maxSlots) }
    }

    fun toggleAccountSelection(
        currentIds: List<String>,
        accountId: String,
        maxSlots: Int = MAX_CARD_SLOTS
    ): List<String> {
        if (maxSlots <= 0) return emptyList()
        val distinct = currentIds.distinct()
        return when {
            accountId in distinct -> distinct - accountId
            distinct.size < maxSlots -> distinct + accountId
            else -> distinct.drop(1) + accountId
        }
    }
}
