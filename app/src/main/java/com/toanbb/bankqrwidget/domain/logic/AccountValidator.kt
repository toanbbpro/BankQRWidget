package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}

object AccountValidator {
    fun validate(
        displayName: String,
        source: QrSource,
        isVietnamese: Boolean = true
    ): ValidationResult {
        if (displayName.isBlank()) {
            return ValidationResult.Invalid(
                if (isVietnamese) "Vui lòng nhập tên hiển thị tài khoản"
                else "Please enter account display name"
            )
        }
        if (displayName.trim().length > 32) {
            return ValidationResult.Invalid(
                if (isVietnamese) "Tên hiển thị tối đa 32 ký tự"
                else "Display name must be at most 32 characters"
            )
        }

        return when (source) {
            is QrSource.BankAccount -> {
                val bin = source.bankBin.trim()
                if (!bin.matches(Regex("^\\d{6}$"))) {
                    return ValidationResult.Invalid(
                        if (isVietnamese) "Mã BIN ngân hàng phải gồm 6 chữ số"
                        else "Bank BIN must be 6 digits"
                    )
                }
                val account = VietQrEncoder.normalizeAccountNumber(source.accountNumber)
                if (account.isEmpty() || account.length > 25) {
                    return ValidationResult.Invalid(
                        if (isVietnamese) "Số tài khoản không hợp lệ (1–25 ký tự)"
                        else "Account number must be 1–25 characters"
                    )
                }
                ValidationResult.Valid
            }

            is QrSource.SavedImage -> {
                if (source.imagePath.isBlank()) {
                    return ValidationResult.Invalid(
                        if (isVietnamese) "Vui lòng chọn ảnh QR"
                        else "Please select a QR image"
                    )
                }
                ValidationResult.Valid
            }

            is QrSource.RawPayload -> {
                if (source.payload.isBlank()) {
                    return ValidationResult.Invalid(
                        if (isVietnamese) "Dữ liệu mã QR không được để trống"
                        else "QR payload must not be empty"
                    )
                }
                ValidationResult.Valid
            }
        }
    }
}
