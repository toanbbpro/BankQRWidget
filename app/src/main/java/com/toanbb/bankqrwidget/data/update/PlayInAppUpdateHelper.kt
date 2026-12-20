package com.toanbb.bankqrwidget.data.update

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

class PlayInAppUpdateHelper(
    activity: Activity,
    private val onFlexibleUpdateDownloaded: () -> Unit
) {
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)

    private val installStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            onFlexibleUpdateDownloaded()
        }
    }

    fun register() {
        runCatching { appUpdateManager.registerListener(installStateListener) }
    }

    fun unregister() {
        runCatching { appUpdateManager.unregisterListener(installStateListener) }
    }

    fun checkForUpdate(
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        onNotAvailableOrError: () -> Unit
    ) {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                handleAppUpdateInfo(info, launcher, onNotAvailableOrError)
            }
            .addOnFailureListener {
                // App likely sideloaded / not installed via Google Play; fallback to GitHub Releases
                onNotAvailableOrError()
            }
    }

    fun completeFlexibleUpdate() {
        runCatching { appUpdateManager.completeUpdate() }
    }

    private fun handleAppUpdateInfo(
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        onNotAvailableOrError: () -> Unit
    ) {
        val canStartFlexible = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)

        if (canStartFlexible) {
            runCatching {
                appUpdateManager.startUpdateFlowForResult(
                    info,
                    launcher,
                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                )
            }.onFailure { onNotAvailableOrError() }
        } else {
            onNotAvailableOrError()
        }
    }
}
