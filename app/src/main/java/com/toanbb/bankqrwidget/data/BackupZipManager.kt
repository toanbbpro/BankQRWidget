package com.toanbb.bankqrwidget.data

import android.content.Context
import android.net.Uri
import com.toanbb.bankqrwidget.domain.logic.BackupCrypto
import com.toanbb.bankqrwidget.domain.logic.BackupHelper
import com.toanbb.bankqrwidget.domain.logic.BackupPasswordRequiredException
import com.toanbb.bankqrwidget.domain.model.AppDataSnapshot
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupZipManager {
    private const val MANIFEST_ENTRY = "snapshot.json"
    private const val IMAGES_DIR_ENTRY = "images/"

    fun exportToUri(
        context: Context,
        uri: Uri,
        snapshot: AppDataSnapshot,
        password: String? = null
    ): Result<Int> = runCatching {
        val output = context.contentResolver.openOutputStream(uri)
            ?: error("Cannot open destination URI")

        var imageCount = 0
        val zipBuffer = ByteArrayOutputStream()
        ZipOutputStream(zipBuffer).use { zos ->
            val manifestBytes = BackupHelper.encodeManifest(snapshot).toByteArray(Charsets.UTF_8)
            zos.putNextEntry(ZipEntry(MANIFEST_ENTRY))
            zos.write(manifestBytes)
            zos.closeEntry()

            val imagePaths = BackupHelper.collectReferencedImagePaths(snapshot)
            val writtenNames = HashSet<String>()
            imagePaths.forEach { path ->
                val file = File(path)
                if (file.exists() && file.isFile) {
                    val safeName = BackupHelper.sanitizeZipFileName(file.name) ?: return@forEach
                    if (writtenNames.add(safeName)) {
                        zos.putNextEntry(ZipEntry("$IMAGES_DIR_ENTRY$safeName"))
                        file.inputStream().use { it.copyTo(zos) }
                        zos.closeEntry()
                        imageCount++
                    }
                }
            }
        }
        val rawBytes = zipBuffer.toByteArray()
        val finalBytes = if (!password.isNullOrEmpty()) {
            BackupCrypto.encrypt(rawBytes, password)
        } else {
            rawBytes
        }
        output.use { rawOut ->
            rawOut.write(finalBytes)
        }
        imageCount
    }

    fun importFromUri(
        context: Context,
        uri: Uri,
        password: String? = null
    ): Result<AppDataSnapshot> = runCatching {
        val input = context.contentResolver.openInputStream(uri)
            ?: error("Cannot open backup URI")

        val archiveBytes = input.use { it.readBytes() }
        val zipBytes = if (BackupCrypto.isEncrypted(archiveBytes)) {
            if (password.isNullOrEmpty()) {
                throw BackupPasswordRequiredException()
            }
            BackupCrypto.decrypt(archiveBytes, password)
        } else {
            archiveBytes
        }

        val imageDir = File(context.filesDir, "qr_images").apply { mkdirs() }
        val canonicalImageDir = imageDir.canonicalPath
        var manifestJson: String? = null
        val restoredPaths = HashMap<String, String>()

        ByteArrayInputStream(zipBytes).use { rawIn ->
            ZipInputStream(rawIn).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val name = entry.name.replace('\\', '/')
                        if (name == MANIFEST_ENTRY) {
                            val bytesOut = ByteArrayOutputStream()
                            zis.copyTo(bytesOut)
                            manifestJson = bytesOut.toString(Charsets.UTF_8.name())
                        } else if (name.startsWith(IMAGES_DIR_ENTRY)) {
                            val safeName = BackupHelper.sanitizeZipFileName(name)
                            if (safeName != null) {
                                val targetFile = File(imageDir, safeName)
                                if (targetFile.canonicalPath.startsWith(canonicalImageDir)) {
                                    FileOutputStream(targetFile).use { fos -> zis.copyTo(fos) }
                                    restoredPaths[safeName] = targetFile.absolutePath
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }

        val rawManifest = manifestJson ?: error("Missing snapshot.json in backup archive")
        val manifest = BackupHelper.decodeManifest(rawManifest)
        BackupHelper.remapImagePaths(manifest.snapshot, restoredPaths)
    }
}
