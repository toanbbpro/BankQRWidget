package com.toanbb.bankqrwidget.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.toanbb.bankqrwidget.BuildConfig
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.data.update.ApkInstaller
import com.toanbb.bankqrwidget.data.update.GitHubReleaseClient
import com.toanbb.bankqrwidget.data.update.PlayInAppUpdateHelper
import com.toanbb.bankqrwidget.lockscreen.LockScreenCardNotifier
import com.toanbb.bankqrwidget.ui.theme.BankQrWidgetTheme
import com.toanbb.bankqrwidget.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private lateinit var playUpdateHelper: PlayInAppUpdateHelper
    private val playUpdateReady = MutableStateFlow(false)
    private val requestedEditAccountId = MutableStateFlow<String?>(null)

    private val playUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { /* Play Store handles flexible download progress */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedEditAccountId.value = intent.getStringExtra(EXTRA_EDIT_ACCOUNT_ID)

        val app = application as QrWidgetApp
        WidgetUpdater.syncPlacedWidgets(this)

        playUpdateHelper = PlayInAppUpdateHelper(
            activity = this,
            onFlexibleUpdateDownloaded = { playUpdateReady.value = true }
        ).also { it.register() }

        val viewModel = SettingsViewModel(
            repository = app.repository,
            onWidgetsChanged = {
                WidgetUpdater.updateAllWidgets(this)
                LockScreenCardNotifier.sync(this)
                AppShortcutHelper.sync(this)
            }
        )

        val releaseClient = GitHubReleaseClient()

        setContent {
            val editAccountId by requestedEditAccountId.collectAsState()
            val snapshot by app.repository.snapshot.collectAsState()
            BankQrWidgetTheme(
                themeMode = snapshot.settings.themeMode,
                language = snapshot.settings.language
            ) {
                SettingsScreen(
                    viewModel = viewModel,
                    currentVersionName = BuildConfig.VERSION_NAME,
                    releaseClient = releaseClient,
                    playUpdateReady = playUpdateReady,
                    requestedEditAccountId = editAccountId,
                    onConsumeRequestedEditAccount = { requestedEditAccountId.value = null },
                    onCheckPlayUpdateFirst = { fallbackToGitHub ->
                        playUpdateHelper.checkForUpdate(playUpdateLauncher, fallbackToGitHub)
                    },
                    onCompletePlayUpdate = {
                        playUpdateHelper.completeFlexibleUpdate()
                    },
                    onInstallApk = { apkFile ->
                        if (ApkInstaller.canInstallPackages(this)) {
                            ApkInstaller.launchInstaller(this, apkFile)
                            true
                        } else {
                            ApkInstaller.openInstallPermissionSettings(this)
                            false
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_EDIT_ACCOUNT_ID)?.let {
            requestedEditAccountId.value = it
        }
    }

    override fun onResume() {
        super.onResume()
        WidgetUpdater.syncPlacedWidgets(this)
    }

    override fun onDestroy() {
        if (::playUpdateHelper.isInitialized) {
            playUpdateHelper.unregister()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_EDIT_ACCOUNT_ID = "extra_edit_account_id"
    }
}
