package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VietQrEncoderTest {
    @Test
    fun `crc16Ccitt matches standard check vector`() {
        assertEquals("29B1", VietQrEncoder.crc16Ccitt("123456789"))
    }

    @Test
    fun `buildStaticPayload contains expected EMVCo VietQR tags and valid CRC`() {
        val payload = VietQrEncoder.buildStaticPayload("970436", "0123456789")
        assertTrue(payload.startsWith("000201010211"))
        assertTrue(payload.contains("A000000727"))
        assertTrue(payload.contains("970436"))
        assertTrue(payload.contains("0123456789"))
        assertTrue(payload.contains("QRIBFTTA"))
        assertTrue(payload.contains("5303704"))
        assertTrue(payload.contains("5802VN"))
        assertTrue(payload.contains("6304"))

        val body = payload.dropLast(4)
        val crc = payload.takeLast(4)
        assertEquals(VietQrEncoder.crc16Ccitt(body), crc)
    }

    @Test
    fun `normalizeAccountNumber removes spaces and dashes and uppercases`() {
        assertEquals("AB12345678", VietQrEncoder.normalizeAccountNumber(" ab-123 456-78 "))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `buildStaticPayload rejects invalid bank bin`() {
        VietQrEncoder.buildStaticPayload("123", "0123456789")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `buildStaticPayload rejects empty account number`() {
        VietQrEncoder.buildStaticPayload("970436", "   ")
    }
}
