package com.toanbb.bankqrwidget.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface QrSource {
    @Serializable
    @SerialName("bank_account")
    data class BankAccount(
        val bankBin: String,
        val accountNumber: String,
        val accountHolder: String = ""
    ) : QrSource

    @Serializable
    @SerialName("saved_image")
    data class SavedImage(
        val imagePath: String
    ) : QrSource

    @Serializable
    @SerialName("raw_payload")
    data class RawPayload(
        val payload: String,
        val bankBin: String? = null,
        val accountNumber: String? = null,
        val accountHolder: String = "",
        val bankCode: String? = null
    ) : QrSource
}

@Serializable
data class QrAmountPreset(
    val id: String,
    val label: String,
    val amountVnd: Long,
    val note: String = ""
)

@Serializable
data class BankAccount(
    val id: String,
    val displayName: String,
    val source: QrSource,
    val accentColorHex: Long = DEFAULT_ACCENT_COLOR,
    val presets: List<QrAmountPreset> = emptyList(),
    val category: String = "",
    val customIconPath: String? = null
) {
    companion object {
        const val DEFAULT_ACCENT_COLOR = 0xFF1565C0L
    }
}

@Serializable
enum class WidgetSize(val slotCount: Int, val label: String) {
    SIZE_1X1(1, "1×1"),
    SIZE_1X2(2, "1×2"),
    SIZE_1X4(4, "1×4"),
    SIZE_2X2(4, "2×2")
}

@Serializable
enum class WidgetOrientation {
    HORIZONTAL,
    VERTICAL
}

@Serializable
data class WidgetSlot(
    val slotIndex: Int,
    val accountId: String? = null,
    val customLabel: String? = null
)

@Serializable
data class WidgetConfig(
    val widgetId: Int,
    val size: WidgetSize,
    val name: String = "BankQR",
    val showHeader: Boolean = true,
    val orientation: WidgetOrientation = WidgetOrientation.HORIZONTAL,
    val backgroundColor: Long = 0xFF101828L,
    val textColor: Long = 0xFFFFFFFFL,
    val accentColor: Long = 0xFF2563EBL,
    val slotColor: Long = 0xFF1D2939L,
    val backgroundAlpha: Float = 0.96f,
    val cornerRadiusDp: Int = 20,
    val showBankName: Boolean = true,
    val showQrBadge: Boolean = true,
    val iconSizeDp: Int = DEFAULT_ICON_SIZE_DP,
    val showDirectQr: Boolean = false,
    val showAccountLabel: Boolean = true,
    val autoAdaptTheme: Boolean = false,
    val darkBackgroundColor: Long = 0xFF101828L,
    val darkSlotColor: Long = 0xFF1D2939L,
    val darkTextColor: Long = 0xFFFFFFFFL,
    val slots: List<WidgetSlot> = List(size.slotCount) { WidgetSlot(slotIndex = it) }
) {
    companion object {
        const val DEFAULT_ICON_SIZE_DP = 20
    }
}

@Serializable
enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Serializable
enum class AppLanguage {
    SYSTEM,
    VI,
    EN
}

@Serializable
data class AppSettings(
    val autoMaxBrightness: Boolean = true,
    val keepScreenOn: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val githubRepo: String = DEFAULT_GITHUB_REPO,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val hasCompletedOnboarding: Boolean = false,
    val lockScreenCardEnabled: Boolean = false,
    val showQrOnLockScreen: Boolean = true,
    val lockScreenAccountIds: List<String> = emptyList(),
    val maskAccountNumber: Boolean = false,
    val requireAuthOnAppOpen: Boolean = false,
    val requireAuthOnEditDelete: Boolean = false,
    val requireAuthOnRestore: Boolean = false,
    val defaultBackgroundColor: Long = 0xFF101828L,
    val defaultTextColor: Long = 0xFFFFFFFFL,
    val defaultAccentColor: Long = 0xFF2563EBL,
    val defaultSlotColor: Long = 0xFF1D2939L
) {
    companion object {
        const val DEFAULT_GITHUB_REPO = "toanbbpro/BankQRWidget"
    }
}

@Serializable
data class AppDataSnapshot(
    val accounts: List<BankAccount> = emptyList(),
    val widgets: List<WidgetConfig> = emptyList(),
    val settings: AppSettings = AppSettings()
)
