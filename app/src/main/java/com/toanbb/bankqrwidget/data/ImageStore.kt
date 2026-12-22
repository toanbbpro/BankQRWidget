package com.toanbb.bankqrwidget.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

interface ImageStore {
    fun deleteImage(path: String): Boolean
    fun exists(path: String): Boolean
}

class InternalImageStore(private val context: Context) : ImageStore {
    private val imageDir: File
        get() = File(context.filesDir, "qr_images").apply { if (!exists()) mkdirs() }

    private val customIconDir: File
        get() = File(context.filesDir, "custom_icons").apply { if (!exists()) mkdirs() }

    fun importFromUri(accountId: String, uri: Uri): String? {
        val resolver = context.contentResolver
        val bitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        val scaled = scaleDownIfNeeded(bitmap, MAX_DIMENSION_PX)
        val outFile = File(imageDir, "${accountId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 92, fos)
        }
        if (scaled !== bitmap) {
            scaled.recycle()
        }
        bitmap.recycle()
        return outFile.absolutePath
    }

    fun importCustomIcon(accountId: String, uri: Uri): String? {
        val resolver = context.contentResolver
        val bitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        val scaled = scaleDownIfNeeded(bitmap, MAX_ICON_PX)
        val outFile = File(customIconDir, "${accountId}_icon_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        if (scaled !== bitmap) {
            scaled.recycle()
        }
        bitmap.recycle()
        return outFile.absolutePath
    }

    fun decodeBitmapFromUri(uri: Uri): Bitmap? {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }

    fun loadBitmap(path: String): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        return BitmapFactory.decodeFile(file.absolutePath)
    }

    override fun deleteImage(path: String): Boolean {
        val file = File(path)
        return file.exists() && file.delete()
    }

    override fun exists(path: String): Boolean = File(path).exists()

    private fun scaleDownIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
        val longest = maxOf(source.width, source.height)
        if (longest <= maxDim) return source
        val ratio = maxDim.toFloat() / longest.toFloat()
        val width = (source.width * ratio).toInt().coerceAtLeast(1)
        val height = (source.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, width, height, true)
    }

    companion object {
        private const val MAX_DIMENSION_PX = 1440
        private const val MAX_ICON_PX = 256
    }
}
