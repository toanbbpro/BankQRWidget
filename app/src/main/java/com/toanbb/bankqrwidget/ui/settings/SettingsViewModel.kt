package com.toanbb.bankqrwidget.ui.settings

import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.data.QrWidgetRepository
import com.toanbb.bankqrwidget.domain.logic.AccountDuplicateHelper
import com.toanbb.bankqrwidget.domain.logic.AccountValidator
import com.toanbb.bankqrwidget.domain.logic.ValidationResult
import com.toanbb.bankqrwidget.domain.model.AppDataSnapshot
import com.toanbb.bankqrwidget.domain.model.AppSettings
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.qr.VietQrParser
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class SettingsViewModel(
    private val repository: QrWidgetRepository,
    private val onWidgetsChanged: () -> Unit = {}
) {
    val snapshot: StateFlow<AppDataSnapshot> = repository.snapshot

    fun findDuplicateAccount(source: QrSource, excludeAccountId: String?): BankAccount? {
        return AccountDuplicateHelper.findDuplicate(
            accounts = snapshot.value.accounts,
            candidateSource = source,
            excludeAccountId = excludeAccountId
        )
    }

    fun saveAccount(
        existingId: String?,
        displayName: String,
        source: QrSource,
        accentColorHex: Long,
        isVietnamese: Boolean = true,
        category: String = "",
        customIconPath: String? = null
    ): ValidationResult {
        val result = AccountValidator.validate(displayName, source, isVietnamese)
        if (result is ValidationResult.Invalid) return result

        val existing = existingId?.let { repository.getAccountById(it) }
        val account = BankAccount(
            id = existingId ?: UUID.randomUUID().toString(),
            displayName = displayName.trim(),
            source = source,
            accentColorHex = accentColorHex,
            presets = existing?.presets.orEmpty(),
            category = category.trim(),
            customIconPath = customIconPath?.takeIf { it.isNotBlank() }
        )
        repository.upsertAccount(account)
        onWidgetsChanged()
        return ValidationResult.Valid
    }

    fun moveAccount(accountId: String, delta: Int) {
        if (repository.moveAccount(accountId, delta)) {
            onWidgetsChanged()
        }
    }

    fun replaceSnapshot(snapshot: AppDataSnapshot) {
        repository.replaceSnapshot(snapshot)
        onWidgetsChanged()
    }

    fun deleteAccount(accountId: String) {
        repository.deleteAccount(accountId)
        onWidgetsChanged()
    }

    fun saveWidgetConfig(config: WidgetConfig) {
        repository.upsertWidget(config)
        onWidgetsChanged()
    }

    fun updateSettings(settings: AppSettings, refreshWidgets: Boolean = false) {
        repository.updateSettings(settings)
        if (refreshWidgets) {
            onWidgetsChanged()
        }
    }

    fun buildSourceFromScannedPayload(rawPayload: String): QrSource.RawPayload {
        val parsed = VietQrParser.parse(rawPayload)
        val matchedBank = BankCatalog.resolve(
            bankBin = parsed.bankBin,
            hintText = rawPayload
        )
        return QrSource.RawPayload(
            payload = parsed.rawPayload,
            bankBin = parsed.bankBin ?: matchedBank?.napasBin,
            accountNumber = parsed.accountNumber,
            bankCode = matchedBank?.code
        )
    }

    fun suggestNameForPayload(rawPayload: String, fallbackName: String = "QR đã quét"): String {
        val parsed = VietQrParser.parse(rawPayload)
        val bankName = BankCatalog.resolve(
            bankBin = parsed.bankBin,
            hintText = rawPayload
        )?.shortName
        return when {
            bankName != null && !parsed.accountNumber.isNullOrBlank() ->
                "$bankName ${parsed.accountNumber.takeLast(4)}"
            bankName != null -> bankName
            else -> fallbackName
        }
    }
}
