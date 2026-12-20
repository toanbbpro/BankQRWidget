package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.domain.qr.VietQrParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VietQrParserTest {
    @Test
    fun `parse extracts bank BIN and account number from generated VietQR`() {
        val raw = VietQrEncoder.buildStaticPayload("970422", "999988887777")
        val parsed = VietQrParser.parse(raw)
        assertEquals("970422", parsed.bankBin)
        assertEquals("999988887777", parsed.accountNumber)
        assertEquals(raw, parsed.rawPayload)
    }

    @Test
    fun `parse returns null bank fields for non-VietQR payload`() {
        val parsed = VietQrParser.parse("https://example.com/hello")
        assertNull(parsed.bankBin)
        assertNull(parsed.accountNumber)
        assertEquals("https://example.com/hello", parsed.rawPayload)
    }

    @Test
    fun `parse handles blank input safely`() {
        val parsed = VietQrParser.parse("   ")
        assertNull(parsed.bankBin)
        assertNull(parsed.accountNumber)
        assertEquals("", parsed.rawPayload)
    }

    @Test
    fun `parse returns null when GUID is not NAPAS`() {
        val merchant = VietQrEncoder.tlv("00", "A000000999")
        val payload = VietQrEncoder.tlv("38", merchant)
        val parsed = VietQrParser.parse(payload)
        assertNull(parsed.bankBin)
        assertNull(parsed.accountNumber)
    }
}
