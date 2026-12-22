package com.toanbb.bankqrwidget.data

import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BankBrandColorsTest {
    @Test
    fun `findColorHex resolves known bank codes and BINs`() {
        assertEquals(0xFF006B3CL, BankBrandColors.findColorHex(bankCode = "vcb"))
        assertEquals(0xFF6B2D90L, BankBrandColors.findColorHex(bankBin = "970423"))
        assertEquals(0xFFA50064L, BankBrandColors.findColorHex(bankCode = "momo"))
        assertNull(BankBrandColors.findColorHex(bankCode = "UNKNOWN", bankBin = "000000"))
    }

    @Test
    fun `findForAccount resolves bank brand color or falls back to account accent`() {
        val tpb = BankAccount("1", "TPB", QrSource.BankAccount("970423", "91196797979"))
        val rawMb = BankAccount("2", "MB", QrSource.RawPayload("000201", bankBin = "970422", accountNumber = "999"))
        val custom = BankAccount("3", "Quán", QrSource.SavedImage("/tmp/a.jpg"), accentColorHex = 0xFF334455L)

        assertEquals(0xFF6B2D90L, BankBrandColors.findForAccount(tpb))
        assertEquals(0xFF141ED2L, BankBrandColors.findForAccount(rawMb))
        assertEquals(0xFF334455L, BankBrandColors.findForAccount(custom))
        assertNull(BankBrandColors.findForAccount(null))
    }
}
