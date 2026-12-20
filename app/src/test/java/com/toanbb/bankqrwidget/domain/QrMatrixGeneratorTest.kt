package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.qr.QrMatrixGenerator
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QrMatrixGeneratorTest {
    @Test
    fun `generate returns square matrix with dark and light pixels`() {
        val payload = VietQrEncoder.buildStaticPayload("970436", "1234567890")
        val matrix = QrMatrixGenerator.generate(payload, sizePx = 128, margin = 2)

        assertEquals(128, matrix.width)
        assertEquals(128, matrix.height)

        var darkCount = 0
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix.isDark(x, y)) darkCount++
            }
        }
        assertTrue(darkCount > 0)
        assertTrue(darkCount < 128 * 128)
        assertFalse(matrix.isDark(-1, 0))
        assertFalse(matrix.isDark(0, 999))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `generate rejects blank payload`() {
        QrMatrixGenerator.generate("   ")
    }
}
