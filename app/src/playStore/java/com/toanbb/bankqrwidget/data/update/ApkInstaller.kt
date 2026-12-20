package com.toanbb.bankqrwidget.data.update

import android.content.Context
import java.io.File

/**
 * Google Play Store flavor stub: Play Store updates are handled exclusively by PlayInAppUpdateHelper,
 * so no REQUEST_INSTALL_PACKAGES or APK installer intents are included in Play Store bundles.
 */
object ApkInstaller {
    fun updateCacheDir(context: Context): File = File(context.cacheDir, "updates")
    fun canInstallPackages(context: Context): Boolean = false
    fun openInstallPermissionSettings(context: Context) {}
    fun launchInstaller(context: Context, apkFile: File): Boolean = false
}
