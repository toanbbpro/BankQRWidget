package com.toanbb.bankqrwidget.domain.qr

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

data class QrMatrix(
    val width: Int,
    val height: Int,
    private val pixels: BooleanArray
) {
    fun isDark(x: Int, y: Int): Boolean {
        if (x !in 0 until width || y !in 0 until height) return false
        return pixels[y * width + x]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is QrMatrix) return false
        return width == other.width && height == other.height && pixels.contentEquals(other.pixels)
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + pixels.contentHashCode()
        return result
    }
}

object QrMatrixGenerator {
    fun generate(payload: String, sizePx: Int = 512, margin: Int = 2): QrMatrix {
        require(payload.isNotBlank()) { "QR payload must not be blank" }
        require(sizePx > 0) { "QR size must be positive" }
        require(margin >= 0) { "QR margin must be non-negative" }

        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to margin,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val pixels = BooleanArray(matrix.width * matrix.height)
        for (y in 0 until matrix.height) {
            val rowOffset = y * matrix.width
            for (x in 0 until matrix.width) {
                pixels[rowOffset + x] = matrix.get(x, y)
            }
        }
        return QrMatrix(matrix.width, matrix.height, pixels)
    }
}
