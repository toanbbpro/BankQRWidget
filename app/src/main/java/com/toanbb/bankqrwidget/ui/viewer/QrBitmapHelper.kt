package com.toanbb.bankqrwidget.ui.viewer

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.toanbb.bankqrwidget.domain.qr.QrMatrix
import com.toanbb.bankqrwidget.domain.qr.QrMatrixGenerator

object QrBitmapHelper {
    fun renderPayloadToBitmap(payload: String, sizePx: Int = 720, margin: Int = 2): Bitmap {
        val matrix = QrMatrixGenerator.generate(payload, sizePx = sizePx, margin = margin)
        return matrixToBitmap(matrix)
    }

    fun matrixToBitmap(matrix: QrMatrix): Bitmap {
        val pixels = IntArray(matrix.width * matrix.height)
        for (y in 0 until matrix.height) {
            val offset = y * matrix.width
            for (x in 0 until matrix.width) {
                pixels[offset + x] = if (matrix.isDark(x, y)) Color.BLACK else Color.WHITE
            }
        }
        return Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
    }

    fun decodeQrFromBitmap(bitmap: Bitmap): String? {
        return runCatching {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val reader = MultiFormatReader().apply {
                setHints(
                    mapOf(
                        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                        DecodeHintType.TRY_HARDER to true,
                        DecodeHintType.CHARACTER_SET to "UTF-8"
                    )
                )
            }
            reader.decode(binaryBitmap).text
        }.getOrNull()
    }
}
