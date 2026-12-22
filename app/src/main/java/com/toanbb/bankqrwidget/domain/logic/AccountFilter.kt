package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource

object AccountFilter {
    fun extractCategories(accounts: List<BankAccount>): List<String> {
        return accounts
            .map { it.category.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    fun filter(
        accounts: List<BankAccount>,
        query: String,
        selectedCategory: String?,
        bankNameLookup: (BankAccount) -> String? = { null }
    ): List<BankAccount> {
        val trimmedQuery = query.trim().lowercase()
        val trimmedCategory = selectedCategory?.trim()?.takeIf { it.isNotEmpty() }

        return accounts.filter { account ->
            val categoryMatch = trimmedCategory == null ||
                account.category.trim().equals(trimmedCategory, ignoreCase = true)
            if (!categoryMatch) return@filter false
            if (trimmedQuery.isEmpty()) return@filter true

            val accountNumber = when (val src = account.source) {
                is QrSource.BankAccount -> "${src.accountNumber} ${src.bankBin}"
                is QrSource.RawPayload -> "${src.accountNumber.orEmpty()} ${src.bankBin.orEmpty()}"
                is QrSource.SavedImage -> ""
            }
            val bankName = bankNameLookup(account).orEmpty()
            account.displayName.lowercase().contains(trimmedQuery) ||
                account.category.lowercase().contains(trimmedQuery) ||
                bankName.lowercase().contains(trimmedQuery) ||
                accountNumber.lowercase().contains(trimmedQuery)
        }
    }

    fun maskAccountNumber(raw: String?): String {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return ""
        return if (clean.length <= 4) {
            "•".repeat(clean.length)
        } else {
            "•••• ${clean.takeLast(4)}"
        }
    }
}
