package com.toanbb.bankqrwidget.ui.viewer

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object QrCardExportHelper {
    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1360
    private const val SHARED_QR_DIR = "shared_qr"

    fun renderCardBitmap(
        qrBitmap: Bitmap,
        bankLogo: Bitmap?,
        title: String,
        bankName: String,
        accountNumber: String?,
        accountHolder: String,
        amountText: String?,
        noteText: String?
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Subtle gradient frame background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                intArrayOf(Color.parseColor("#0F172A"), Color.parseColor("#1E3A8A")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Inner crisp white card
        val cardRect = RectF(64f, 64f, CARD_WIDTH - 64f, CARD_HEIGHT - 64f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

        val centerX = CARD_WIDTH / 2f
        var cursorY = 140f

        // Bank logo (circular clip)
        if (bankLogo != null) {
            val logoSize = 96f
            val logoLeft = centerX - logoSize / 2f
            val clipPath = Path().apply {
                addCircle(centerX, cursorY + logoSize / 2f, logoSize / 2f, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(
                bankLogo,
                null,
                RectF(logoLeft, cursorY, logoLeft + logoSize, cursorY + logoSize),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
            canvas.restore()
            cursorY += logoSize + 36f
        }

        // Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title.ifBlank { "Bank QR" }, centerX, cursorY, titlePaint)
        cursorY += 48f

        // Bank name subtitle
        if (bankName.isNotBlank()) {
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 34f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(bankName, centerX, cursorY, subPaint)
            cursorY += 44f
        }

        // QR image frame
        val qrBoxSize = 620f
        val qrLeft = centerX - qrBoxSize / 2f
        val qrTop = cursorY + 12f
        val qrBorderRect = RectF(qrLeft - 16f, qrTop - 16f, qrLeft + qrBoxSize + 16f, qrTop + qrBoxSize + 16f)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(qrBorderRect, 28f, 28f, borderPaint)
        canvas.drawBitmap(
            qrBitmap,
            null,
            RectF(qrLeft, qrTop, qrLeft + qrBoxSize, qrTop + qrBoxSize),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )
        cursorY = qrTop + qrBoxSize + 64f

        // Amount & transfer note badge (for dynamic VietQR)
        if (!amountText.isNullOrBlank()) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EFF6FF")
            }
            val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1D4ED8")
                textSize = 44f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val textWidth = amountPaint.measureText(amountText)
            val pillRect = RectF(
                centerX - textWidth / 2f - 44f,
                cursorY - 46f,
                centerX + textWidth / 2f + 44f,
                cursorY + 20f
            )
            canvas.drawRoundRect(pillRect, 36f, 36f, pillPaint)
            canvas.drawText(amountText, centerX, cursorY, amountPaint)
            cursorY += 54f
        }

        if (!noteText.isNullOrBlank()) {
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 30f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(noteText, centerX, cursorY, notePaint)
            cursorY += 46f
        }

        // Account holder & number
        if (accountHolder.isNotBlank()) {
            val holderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(accountHolder.uppercase(), centerX, cursorY, holderPaint)
            cursorY += 46f
        }

        if (!accountNumber.isNullOrBlank()) {
            val accPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2563EB")
                textSize = 40f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(accountNumber, centerX, cursorY, accPaint)
        }

        // Subtle footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Bank QR Widget", centerX, CARD_HEIGHT - 104f, footerPaint)

        return bitmap
    }

    fun shareCard(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String,
        chooserTitle: String
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, SHARED_QR_DIR).apply { mkdirs() }
            val safeName = sanitizeFileName(fileNamePrefix)
            val file = File(dir, "${safeName}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    fun saveToGallery(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String
    ): Boolean {
        val safeName = sanitizeFileName(fileNamePrefix)
        val fileName = "${safeName}_${System.currentTimeMillis()}.png"
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/BankQRWidget")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: run {
                    resolver.delete(uri, null, null)
                    return false
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "BankQRWidget"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                true
            }
        }.getOrDefault(false)
    }

    private fun sanitizeFileName(raw: String): String {
        return raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "bank_qr" }
            .take(32)
    }
}
