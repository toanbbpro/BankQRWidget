package com.toanbb.bankqrwidget.domain.logic

import com.toanbb.bankqrwidget.domain.model.AppDataSnapshot
import com.toanbb.bankqrwidget.domain.model.QrSource
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupManifest(
    val backupVersion: Int = CURRENT_VERSION,
    val createdAtEpochMs: Long = 0L,
    val snapshot: AppDataSnapshot
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

object BackupHelper {
    private val backupJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeManifest(snapshot: AppDataSnapshot, timestampMs: Long = System.currentTimeMillis()): String {
        return backupJson.encodeToString(
            BackupManifest(
                backupVersion = BackupManifest.CURRENT_VERSION,
                createdAtEpochMs = timestampMs,
                snapshot = snapshot
            )
        )
    }

    fun decodeManifest(rawJson: String): BackupManifest {
        return backupJson.decodeFromString(rawJson)
    }

    fun sanitizeZipFileName(entryName: String): String? {
        val normalized = entryName.replace('\\', '/')
        if (normalized.contains("..") || normalized.startsWith("/")) return null
        val fileName = normalized.substringAfterLast('/')
        if (fileName.isBlank() || fileName == "." || fileName == "..") return null
        return fileName
    }

    fun collectReferencedImagePaths(snapshot: AppDataSnapshot): List<String> {
        val qrImages = snapshot.accounts.mapNotNull { (it.source as? QrSource.SavedImage)?.imagePath }
        val customIcons = snapshot.accounts.mapNotNull { it.customIconPath?.takeIf { p -> p.isNotBlank() } }
        return (qrImages + customIcons).distinct()
    }

    fun remapImagePaths(
        snapshot: AppDataSnapshot,
        restoredPathByFileName: Map<String, String>
    ): AppDataSnapshot {
        val updatedAccounts = snapshot.accounts.map { account ->
            val remappedSource = when (val source = account.source) {
                is QrSource.SavedImage -> {
                    val fileName = source.imagePath.replace('\\', '/').substringAfterLast('/')
                    val remapped = restoredPathByFileName[fileName]
                    if (remapped != null) source.copy(imagePath = remapped) else source
                }
                else -> source
            }
            val remappedIcon = account.customIconPath?.let { path ->
                val fileName = path.replace('\\', '/').substringAfterLast('/')
                restoredPathByFileName[fileName] ?: path
            }
            account.copy(source = remappedSource, customIconPath = remappedIcon)
        }
        val sanitizedWidgets = snapshot.widgets.map { WidgetConfigResolver.sanitize(it) }
        return snapshot.copy(accounts = updatedAccounts, widgets = sanitizedWidgets)
    }
}
