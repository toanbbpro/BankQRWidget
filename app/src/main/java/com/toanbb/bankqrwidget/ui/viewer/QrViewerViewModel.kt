package com.toanbb.bankqrwidget.ui.viewer

import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.data.QrWidgetRepository
import com.toanbb.bankqrwidget.domain.model.QrAmountPreset
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import java.util.UUID

sealed interface QrDisplayContent {
    data class GeneratedQr(val payload: String) : QrDisplayContent
    data class SavedQrImage(val imagePath: String) : QrDisplayContent
}

data class QrViewerUiState(
    val found: Boolean = false,
    val accountId: String? = null,
    val isEditableManual: Boolean = false,
    val title: String = "",
    val bankName: String = "",
    val bankBin: String? = null,
    val bankLogoAssetPath: String? = null,
    val accountNumber: String? = null,
    val accountHolder: String = "",
    val content: QrDisplayContent? = null,
    val canGenerateDynamicQr: Boolean = false,
    val presets: List<QrAmountPreset> = emptyList(),
    val maskAccountNumber: Boolean = false,
    val autoMaxBrightness: Boolean = true,
    val keepScreenOn: Boolean = true,
    val errorMessage: String? = null
)

class QrViewerViewModel(
    private val repository: QrWidgetRepository
) {
    fun loadAccount(accountId: String?, overrideLabel: String? = null): QrViewerUiState {
        val settings = repository.getSettings()
        if (accountId.isNullOrBlank()) {
            return QrViewerUiState(
                found = false,
                autoMaxBrightness = settings.autoMaxBrightness,
                keepScreenOn = settings.keepScreenOn,
                errorMessage = "Không tìm thấy tài khoản QR"
            )
        }

        val account = repository.getAccountById(accountId) ?: return QrViewerUiState(
            found = false,
            autoMaxBrightness = settings.autoMaxBrightness,
            keepScreenOn = settings.keepScreenOn,
            errorMessage = "Tài khoản này đã bị xóa"
        )

        val title = overrideLabel?.takeIf { it.isNotBlank() } ?: account.displayName

        return when (val source = account.source) {
            is QrSource.BankAccount -> {
                val bank = BankCatalog.findByBin(source.bankBin)
                val payload = runCatching {
                    VietQrEncoder.buildStaticPayload(source.bankBin, source.accountNumber)
                }.getOrNull()

                if (payload == null) {
                    QrViewerUiState(
                        found = false,
                        title = title,
                        errorMessage = "Không thể tạo mã VietQR từ thông tin tài khoản"
                    )
                } else {
                    QrViewerUiState(
                        found = true,
                        accountId = account.id,
                        isEditableManual = true,
                        title = title,
                        bankName = bank?.shortName ?: "BIN ${source.bankBin}",
                        bankBin = source.bankBin,
                        bankLogoAssetPath = bank?.logoAssetPath,
                        accountNumber = VietQrEncoder.normalizeAccountNumber(source.accountNumber),
                        accountHolder = source.accountHolder,
                        content = QrDisplayContent.GeneratedQr(payload),
                        canGenerateDynamicQr = true,
                        presets = account.presets,
                        maskAccountNumber = settings.maskAccountNumber,
                        autoMaxBrightness = settings.autoMaxBrightness,
                        keepScreenOn = settings.keepScreenOn
                    )
                }
            }

            is QrSource.SavedImage -> {
                val matchedBank = BankCatalog.findByNameOrText(account.displayName)
                QrViewerUiState(
                    found = true,
                    accountId = account.id,
                    isEditableManual = false,
                    title = title,
                    bankName = matchedBank?.shortName ?: "Ảnh QR đã lưu",
                    bankLogoAssetPath = matchedBank?.logoAssetPath,
                    accountNumber = null,
                    accountHolder = "",
                    content = QrDisplayContent.SavedQrImage(source.imagePath),
                    maskAccountNumber = settings.maskAccountNumber,
                    autoMaxBrightness = settings.autoMaxBrightness,
                    keepScreenOn = settings.keepScreenOn
                )
            }

            is QrSource.RawPayload -> {
                val bank = BankCatalog.resolve(
                    bankBin = source.bankBin,
                    bankCode = source.bankCode,
                    hintText = "${account.displayName} ${source.payload}"
                )
                val resolvedBin = source.bankBin ?: bank?.napasBin
                val canDynamic = !resolvedBin.isNullOrBlank() &&
                    resolvedBin.matches(Regex("^\\d{6}$")) &&
                    !source.accountNumber.isNullOrBlank()
                QrViewerUiState(
                    found = true,
                    accountId = account.id,
                    isEditableManual = false,
                    title = title,
                    bankName = bank?.shortName ?: source.bankBin?.let { "BIN $it" } ?: "Mã QR đã quét",
                    bankBin = resolvedBin,
                    bankLogoAssetPath = bank?.logoAssetPath,
                    accountNumber = source.accountNumber,
                    accountHolder = source.accountHolder,
                    content = QrDisplayContent.GeneratedQr(source.payload),
                    canGenerateDynamicQr = canDynamic,
                    presets = account.presets,
                    maskAccountNumber = settings.maskAccountNumber,
                    autoMaxBrightness = settings.autoMaxBrightness,
                    keepScreenOn = settings.keepScreenOn
                )
            }
        }
    }

    fun buildPayloadWithAmount(
        state: QrViewerUiState,
        amountVnd: Long?,
        note: String?
    ): String? {
        val bin = state.bankBin ?: return null
        val acc = state.accountNumber ?: return null
        return runCatching {
            VietQrEncoder.buildDynamicPayload(
                bankBin = bin,
                accountNumber = acc,
                amountVnd = amountVnd,
                description = note
            )
        }.getOrNull()
    }

    fun savePreset(
        accountId: String,
        label: String,
        amountVnd: Long,
        note: String = ""
    ): QrAmountPreset? {
        if (amountVnd <= 0L) return null
        val account = repository.getAccountById(accountId) ?: return null
        val cleanNote = VietQrEncoder.normalizeTransferNote(note)
        val cleanLabel = label.trim().ifBlank { "${amountVnd / 1000}k" }
        val preset = QrAmountPreset(
            id = UUID.randomUUID().toString(),
            label = cleanLabel,
            amountVnd = amountVnd,
            note = cleanNote
        )
        val updatedPresets = (account.presets + preset).takeLast(MAX_PRESETS)
        repository.upsertAccount(account.copy(presets = updatedPresets))
        return preset
    }

    fun deletePreset(accountId: String, presetId: String): Boolean {
        val account = repository.getAccountById(accountId) ?: return false
        val updated = account.presets.filterNot { it.id == presetId }
        if (updated.size == account.presets.size) return false
        repository.upsertAccount(account.copy(presets = updated))
        return true
    }

    companion object {
        const val MAX_PRESETS = 10
    }
}
