package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.AccountValidator
import com.toanbb.bankqrwidget.domain.logic.ValidationResult
import com.toanbb.bankqrwidget.domain.model.QrSource
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountValidatorTest {
    @Test
    fun `valid bank account passes validation`() {
        val result = AccountValidator.validate(
            "VCB chính",
            QrSource.BankAccount(bankBin = "970436", accountNumber = "0123456789")
        )
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `blank display name fails validation`() {
        val result = AccountValidator.validate(
            "   ",
            QrSource.BankAccount(bankBin = "970436", accountNumber = "0123456789")
        )
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `too long display name fails validation`() {
        val result = AccountValidator.validate(
            "A".repeat(33),
            QrSource.BankAccount(bankBin = "970436", accountNumber = "0123456789")
        )
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `invalid bank bin fails validation`() {
        val result = AccountValidator.validate(
            "MB",
            QrSource.BankAccount(bankBin = "12AB56", accountNumber = "0123456789")
        )
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `saved image requires non-blank path`() {
        assertTrue(AccountValidator.validate("Ảnh QR", QrSource.SavedImage("")) is ValidationResult.Invalid)
        assertTrue(AccountValidator.validate("Ảnh QR", QrSource.SavedImage("/files/a.jpg")) is ValidationResult.Valid)
    }

    @Test
    fun `raw payload requires non-blank content`() {
        assertTrue(AccountValidator.validate("QR quét", QrSource.RawPayload("  ")) is ValidationResult.Invalid)
        assertTrue(AccountValidator.validate("QR quét", QrSource.RawPayload("000201...")) is ValidationResult.Valid)
    }

    @Test
    fun `english validation messages are returned when isVietnamese is false`() {
        val emptyName = AccountValidator.validate("", QrSource.BankAccount("970436", "123"), isVietnamese = false)
        assertTrue(emptyName is ValidationResult.Invalid)
        assertTrue((emptyName as ValidationResult.Invalid).message.contains("display name"))

        val badBin = AccountValidator.validate("VCB", QrSource.BankAccount("123", "123"), isVietnamese = false)
        assertTrue((badBin as ValidationResult.Invalid).message.contains("6 digits"))
    }
}
