package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountDuplicateHelperTest {
    private val existingAccounts = listOf(
        BankAccount(
            id = "acc-1",
            displayName = "TPBank Cá nhân",
            source = QrSource.BankAccount("970423", "91196797979", "TOAN"),
            accentColorHex = 0xFF7B2CBF
        ),
        BankAccount(
            id = "acc-2",
            displayName = "Momo Raw",
            source = QrSource.RawPayload("000201010211...RAW", bankBin = null, accountNumber = null),
            accentColorHex = 0xFFD82D8B
        ),
        BankAccount(
            id = "acc-3",
            displayName = "Saved Img",
            source = QrSource.SavedImage("/data/user/0/app/files/qr.png"),
            accentColorHex = 0xFF0057B8
        )
    )

    @Test
    fun `findDuplicate detects matching bankBin and accountNumber across BankAccount and RawPayload`() {
        val candidate = QrSource.RawPayload("000201...", bankBin = "970423", accountNumber = " 91196797979 ")
        val match = AccountDuplicateHelper.findDuplicate(existingAccounts, candidate)
        assertEquals("acc-1", match?.id)
    }

    @Test
    fun `findDuplicate excludes own accountId when editing`() {
        val candidate = QrSource.BankAccount("970423", "91196797979", "TOAN")
        assertNull(AccountDuplicateHelper.findDuplicate(existingAccounts, candidate, excludeAccountId = "acc-1"))
    }

    @Test
    fun `findDuplicate matches raw payload without bank metadata`() {
        val candidate = QrSource.RawPayload("000201010211...RAW")
        val match = AccountDuplicateHelper.findDuplicate(existingAccounts, candidate)
        assertEquals("acc-2", match?.id)
    }

    @Test
    fun `findDuplicate returns null for SavedImage or different account`() {
        assertNull(AccountDuplicateHelper.findDuplicate(existingAccounts, QrSource.SavedImage("/tmp/x.png")))
        assertNull(
            AccountDuplicateHelper.findDuplicate(
                existingAccounts,
                QrSource.BankAccount("970436", "000011112222", "OTHER")
            )
        )
    }
}
