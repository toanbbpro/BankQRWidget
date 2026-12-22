package com.toanbb.bankqrwidget.ui.settings

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.ui.viewer.QrViewerActivity

object AppShortcutHelper {
    private const val MAX_SHORTCUTS = 3

    fun sync(context: Context) {
        val app = context.applicationContext as? QrWidgetApp ?: return
        val accounts = app.repository.getAccounts().take(MAX_SHORTCUTS)
        if (accounts.isEmpty()) {
            ShortcutManagerCompat.removeAllDynamicShortcuts(context)
            return
        }

        val shortcuts = accounts.map { account ->
            val bankLogo = app.bankLogoLoader.loadLogoForAccount(account)
            val icon = if (bankLogo != null) {
                IconCompat.createWithBitmap(bankLogo)
            } else {
                IconCompat.createWithResource(context, R.mipmap.ic_launcher)
            }
            val longLabel = when (val src = account.source) {
                is QrSource.BankAccount -> {
                    val bank = BankCatalog.findByBin(src.bankBin)?.shortName
                    if (bank != null) "${account.displayName} ($bank)" else account.displayName
                }
                else -> account.displayName
            }
            val intent = Intent(context, QrViewerActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra(QrViewerActivity.EXTRA_ACCOUNT_ID, account.id)
                putExtra(QrViewerActivity.EXTRA_FROM_WIDGET, true)
            }
            ShortcutInfoCompat.Builder(context, "qr_acc_${account.id}")
                .setShortLabel(account.displayName.take(24))
                .setLongLabel(longLabel.take(40))
                .setIcon(icon)
                .setIntent(intent)
                .build()
        }

        runCatching {
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        }
    }
}
