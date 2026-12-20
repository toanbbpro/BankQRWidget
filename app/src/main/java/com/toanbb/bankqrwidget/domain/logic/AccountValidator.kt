package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}

object AccountValidator {
    fun validate(displayName: String, source: QrSource): ValidationResult {
        if (displayName.isBlank()) {
            return ValidationResult.Invalid("Vui lòng nhập tên hiển thị tài khoản")
        }
        if (displayName.trim().length > 32) {
            return ValidationResult.Invalid("Tên hiển thị tối đa 32 ký tự")
        }

        return when (source) {
            is QrSource.BankAccount -> {
                val bin = source.bankBin.trim()
                if (!bin.matches(Regex("^\\d{6}$"))) {
                    return ValidationResult.Invalid("Mã BIN ngân hàng phải gồm 6 chữ số")
                }
                val account = VietQrEncoder.normalizeAccountNumber(source.accountNumber)
                if (account.isEmpty() || account.length > 25) {
                    return ValidationResult.Invalid("Số tài khoản không hợp lệ (1–25 ký tự)")
                }
                ValidationResult.Valid
            }

            is QrSource.SavedImage -> {
                if (source.imagePath.isBlank()) {
                    return ValidationResult.Invalid("Vui lòng chọn ảnh QR")
                }
                ValidationResult.Valid
            }

            is QrSource.RawPayload -> {
                if (source.payload.isBlank()) {
                    return ValidationResult.Invalid("Dữ liệu mã QR không được để trống")
                }
                ValidationResult.Valid
            }
        }
    }
}
