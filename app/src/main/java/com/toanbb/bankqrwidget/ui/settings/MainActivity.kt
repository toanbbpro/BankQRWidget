package com.toanbb.bankqrwidget.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.toanbb.bankqrwidget.BuildConfig
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.data.update.ApkInstaller
import com.toanbb.bankqrwidget.data.update.GitHubReleaseClient
import com.toanbb.bankqrwidget.data.update.PlayInAppUpdateHelper
import com.toanbb.bankqrwidget.lockscreen.LockScreenCardNotifier
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.theme.BankQrWidgetTheme
import com.toanbb.bankqrwidget.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : FragmentActivity() {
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
            var isAppUnlocked by remember {
                mutableStateOf(!snapshot.settings.requireAuthOnAppOpen || !BiometricAuthHelper.canAuthenticate(this))
            }
            BankQrWidgetTheme(
                themeMode = snapshot.settings.themeMode,
                language = snapshot.settings.language
            ) {
                val strings = LocalAppStrings.current
                if (!isAppUnlocked) {
                    LaunchedEffect(Unit) {
                        BiometricAuthHelper.authenticate(
                            activity = this@MainActivity,
                            title = strings.biometricPromptTitle,
                            subtitle = strings.biometricPromptAppSubtitle,
                            onSuccess = { isAppUnlocked = true }
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(R.drawable.app_logo),
                                contentDescription = "Bank QR Widget",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = strings.appLockedTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.appLockedSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    BiometricAuthHelper.authenticate(
                                        activity = this@MainActivity,
                                        title = strings.biometricPromptTitle,
                                        subtitle = strings.biometricPromptAppSubtitle,
                                        onSuccess = { isAppUnlocked = true }
                                    )
                                }
                            ) {
                                Text(strings.unlockAppBtn)
                            }
                        }
                    }
                } else {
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
