package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.AccountFilter
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountFilterTest {
    private val accounts = listOf(
        BankAccount("a1", "TPBank Chính", QrSource.BankAccount("970423", "91196797979"), category = "Cá nhân"),
        BankAccount("a2", "Quán Trà Sữa", QrSource.BankAccount("970436", "0123456789"), category = "Kinh doanh"),
        BankAccount("a3", "QR Ảnh", QrSource.SavedImage("/files/qr.jpg"), category = "Cá nhân"),
        BankAccount("a4", "Ví MoMo", QrSource.RawPayload("000201", bankBin = "971025", accountNumber = "0908889999"), category = "")
    )

    @Test
    fun `extractCategories returns distinct trimmed categories in order`() {
        assertEquals(listOf("Cá nhân", "Kinh doanh"), AccountFilter.extractCategories(accounts))
        assertEquals(emptyList<String>(), AccountFilter.extractCategories(emptyList()))
    }

    @Test
    fun `filter matches query across name bank account number and category`() {
        assertEquals(4, AccountFilter.filter(accounts, "", null).size)
        assertEquals(listOf("a1", "a3"), AccountFilter.filter(accounts, "", "Cá nhân").map { it.id })
        assertEquals(listOf("a2"), AccountFilter.filter(accounts, "012345", null).map { it.id })
        assertEquals(listOf("a4"), AccountFilter.filter(accounts, "090888", null).map { it.id })
        assertEquals(listOf("a2"), AccountFilter.filter(accounts, "vietcombank", null) { acc ->
            if (acc.id == "a2") "Vietcombank" else null
        }.map { it.id })
        assertEquals(listOf("a1"), AccountFilter.filter(accounts, "chính", "Cá nhân").map { it.id })
    }

    @Test
    fun `maskAccountNumber masks prefix while keeping last 4 chars`() {
        assertEquals("", AccountFilter.maskAccountNumber(null))
        assertEquals("", AccountFilter.maskAccountNumber("   "))
        assertEquals("•••", AccountFilter.maskAccountNumber("123"))
        assertEquals("••••", AccountFilter.maskAccountNumber("1234"))
        assertEquals("•••• 7979", AccountFilter.maskAccountNumber("91196797979"))
    }
}
