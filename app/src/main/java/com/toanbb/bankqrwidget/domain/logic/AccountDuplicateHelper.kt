package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource

/**
 * Detects whether a candidate QR source matches an already-saved bank account.
 */
object AccountDuplicateHelper {
    private fun extractKey(source: QrSource): Pair<String, String>? = when (source) {
        is QrSource.BankAccount -> {
            val bin = source.bankBin.trim()
            val acct = source.accountNumber.trim()
            if (bin.isNotEmpty() && acct.isNotEmpty()) bin.lowercase() to acct.lowercase() else null
        }
        is QrSource.RawPayload -> {
            val bin = source.bankBin?.trim().orEmpty()
            val acct = source.accountNumber?.trim().orEmpty()
            when {
                bin.isNotEmpty() && acct.isNotEmpty() -> bin.lowercase() to acct.lowercase()
                source.payload.isNotBlank() -> "__raw__" to source.payload.trim()
                else -> null
            }
        }
        is QrSource.SavedImage -> null
    }

    fun findDuplicate(
        accounts: List<BankAccount>,
        candidateSource: QrSource,
        excludeAccountId: String? = null
    ): BankAccount? {
        val candidateKey = extractKey(candidateSource) ?: return null
        return accounts.firstOrNull { account ->
            account.id != excludeAccountId && extractKey(account.source) == candidateKey
        }
    }
}
