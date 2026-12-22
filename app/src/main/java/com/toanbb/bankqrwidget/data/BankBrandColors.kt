package com.toanbb.bankqrwidget.data

import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource

object BankBrandColors {
    private val colorByCode: Map<String, Long> = mapOf(
        "VCB" to 0xFF006B3CL,
        "TPB" to 0xFF6B2D90L,
        "MB" to 0xFF141ED2L,
        "TCB" to 0xFFD9261CL,
        "BIDV" to 0xFF006B68L,
        "ICB" to 0xFF00599DL,
        "ACB" to 0xFF0072BCL,
        "VPB" to 0xFF008F4CL,
        "VBA" to 0xFFAE1C3FL,
        "STB" to 0xFF005BAA,
        "VIB" to 0xFF0066B3L,
        "HDB" to 0xFFD91E2AL,
        "OCB" to 0xFF008C45L,
        "MSB" to 0xFFE55300L,
        "SHB" to 0xFFE85D04L,
        "LPB" to 0xFFE67E22L,
        "EIB" to 0xFF005DA6L,
        "SEAB" to 0xFFD32F2FL,
        "NAB" to 0xFFE0A800L,
        "MOMO" to 0xFFA50064L,
        "ZALOPAY" to 0xFF008FE5L,
        "CAKE" to 0xFFFF3E80L,
        "UBANK" to 0xFF2563EBL,
        "TIMO" to 0xFF6D28D9L,
        "VTLMONEY" to 0xFFEE0033L,
        "VNPTMONEY" to 0xFF0066FFL,
        "SHBVN" to 0xFF0046FFL,
        "HSBC" to 0xFFDB0011L
    )

    fun findColorHex(bankCode: String? = null, bankBin: String? = null): Long? {
        val normalizedCode = bankCode?.trim()?.uppercase()
        if (!normalizedCode.isNullOrBlank()) {
            colorByCode[normalizedCode]?.let { return it }
        }
        val byBinCode = bankBin?.let { BankCatalog.findByBin(it)?.code }?.uppercase()
        return byBinCode?.let { colorByCode[it] }
    }

    fun findForAccount(account: BankAccount?): Long? {
        account ?: return null
        val bank = when (val src = account.source) {
            is QrSource.BankAccount -> BankCatalog.findByBin(src.bankBin)
            is QrSource.RawPayload -> BankCatalog.resolve(
                bankBin = src.bankBin,
                bankCode = src.bankCode,
                hintText = "${account.displayName} ${src.payload}"
            )
            is QrSource.SavedImage -> BankCatalog.findByNameOrText(account.displayName)
        }
        return findColorHex(bank?.code, bank?.napasBin) ?: account.accentColorHex
    }
}
