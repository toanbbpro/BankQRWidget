package com.toanbb.bankqrwidget

import android.app.Application
import com.toanbb.bankqrwidget.data.BankLogoLoader
import com.toanbb.bankqrwidget.data.InternalImageStore
import com.toanbb.bankqrwidget.data.QrWidgetRepository
import com.toanbb.bankqrwidget.data.SharedPreferencesLocalStorage
import com.toanbb.bankqrwidget.lockscreen.LockScreenCardNotifier
import com.toanbb.bankqrwidget.ui.settings.AppShortcutHelper

class QrWidgetApp : Application() {
    lateinit var imageStore: InternalImageStore
        private set

    lateinit var bankLogoLoader: BankLogoLoader
        private set

    lateinit var repository: QrWidgetRepository
        private set

    override fun onCreate() {
        super.onCreate()
        imageStore = InternalImageStore(this)
        bankLogoLoader = BankLogoLoader(this)
        repository = QrWidgetRepository(
            localStorage = SharedPreferencesLocalStorage(this),
            imageStore = imageStore
        )
        LockScreenCardNotifier.sync(this)
        AppShortcutHelper.sync(this)
    }
}
