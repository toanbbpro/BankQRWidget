package com.toanbb.bankqrwidget.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.BankInfo
import com.toanbb.bankqrwidget.domain.model.QrSource
import java.util.concurrent.ConcurrentHashMap

class BankLogoLoader(private val context: Context) {
    private val cache = ConcurrentHashMap<String, Bitmap>()

    fun loadLogo(bank: BankInfo?): Bitmap? {
        bank ?: return null
        cache[bank.logoAssetPath]?.let { return it }
        val decoded = runCatching {
            context.assets.open(bank.logoAssetPath).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull() ?: return null
        cache[bank.logoAssetPath] = decoded
        return decoded
    }

    fun resolveBank(account: BankAccount?): BankInfo? {
        account ?: return null
        return when (val source = account.source) {
            is QrSource.BankAccount -> BankCatalog.resolve(bankBin = source.bankBin)
            is QrSource.RawPayload -> BankCatalog.resolve(
                bankBin = source.bankBin,
                bankCode = source.bankCode,
                hintText = account.displayName + " " + source.payload
            )
            is QrSource.SavedImage -> BankCatalog.findByNameOrText(account.displayName)
        }
    }

    fun loadLogoForAccount(account: BankAccount?): Bitmap? = loadLogo(resolveBank(account))
}
