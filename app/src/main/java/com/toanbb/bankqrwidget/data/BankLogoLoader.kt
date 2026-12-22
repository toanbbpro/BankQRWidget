package com.toanbb.bankqrwidget.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.BankInfo
import com.toanbb.bankqrwidget.domain.model.QrSource
import java.io.File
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

    fun loadLogoForAccount(account: BankAccount?): Bitmap? {
        account ?: return null
        val customPath = account.customIconPath
        if (!customPath.isNullOrBlank()) {
            cache[customPath]?.let { return it }
            val file = File(customPath)
            if (file.exists()) {
                val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                if (decoded != null) {
                    cache[customPath] = decoded
                    return decoded
                }
            }
        }
        return loadLogo(resolveBank(account))
    }
}
