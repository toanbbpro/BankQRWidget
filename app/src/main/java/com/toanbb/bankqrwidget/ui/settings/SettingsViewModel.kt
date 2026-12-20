package com.toanbb.bankqrwidget.ui.settings

import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.data.QrWidgetRepository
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

    fun saveAccount(
        existingId: String?,
        displayName: String,
        source: QrSource,
        accentColorHex: Long
    ): ValidationResult {
        val result = AccountValidator.validate(displayName, source)
        if (result is ValidationResult.Invalid) return result

        val account = BankAccount(
            id = existingId ?: UUID.randomUUID().toString(),
            displayName = displayName.trim(),
            source = source,
            accentColorHex = accentColorHex
        )
        repository.upsertAccount(account)
        onWidgetsChanged()
        return ValidationResult.Valid
    }

    fun deleteAccount(accountId: String) {
        repository.deleteAccount(accountId)
        onWidgetsChanged()
    }

    fun saveWidgetConfig(config: WidgetConfig) {
        repository.upsertWidget(config)
        onWidgetsChanged()
    }

    fun updateSettings(settings: AppSettings) {
        repository.updateSettings(settings)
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

    fun suggestNameForPayload(rawPayload: String): String {
        val parsed = VietQrParser.parse(rawPayload)
        val bankName = BankCatalog.resolve(
            bankBin = parsed.bankBin,
            hintText = rawPayload
        )?.shortName
        return when {
            bankName != null && !parsed.accountNumber.isNullOrBlank() ->
                "$bankName ${parsed.accountNumber.takeLast(4)}"
            bankName != null -> bankName
            else -> "QR đã quét"
        }
    }
}
