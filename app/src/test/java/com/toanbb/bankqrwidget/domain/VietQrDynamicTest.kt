package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.domain.qr.VietQrParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VietQrDynamicTest {
    @Test
    fun `buildDynamicPayload with null or zero amount stays static`() {
        val staticRef = VietQrEncoder.buildStaticPayload("970423", "91196797979")
        assertEquals(staticRef, VietQrEncoder.buildDynamicPayload("970423", "91196797979", null, null))
        assertEquals(staticRef, VietQrEncoder.buildDynamicPayload("970423", "91196797979", 0L, ""))
        assertEquals(staticRef, VietQrEncoder.buildDynamicPayload("970423", "91196797979", -5000L, "   "))
    }

    @Test
    fun `buildDynamicPayload encodes dynamic flag amount note and valid CRC`() {
        val payload = VietQrEncoder.buildDynamicPayload(
            bankBin = "970423",
            accountNumber = "91196797979",
            amountVnd = 150_000L,
            description = "Tiền nhà tháng 12 — Đợt 1!"
        )

        assertTrue(payload.startsWith("000201010212"))
        val body = payload.dropLast(4)
        val crc = payload.takeLast(4)
        assertEquals(VietQrEncoder.crc16Ccitt(body), crc)

        val parsed = VietQrParser.parse(payload)
        assertEquals("970423", parsed.bankBin)
        assertEquals("91196797979", parsed.accountNumber)

        val topTags = VietQrParser.parseTlv(payload)
        assertEquals("12", topTags["01"])
        assertEquals("150000", topTags["54"])
        val additional = VietQrParser.parseTlv(requireNotNull(topTags["62"]))
        assertEquals("Tien nha thang 12 Dot 1", additional["08"])
    }

    @Test
    fun `buildDynamicPayload supports note without amount`() {
        val payload = VietQrEncoder.buildDynamicPayload(
            bankBin = "970436",
            accountNumber = "0123456789",
            amountVnd = null,
            description = "Cà phê sáng"
        )
        val topTags = VietQrParser.parseTlv(payload)
        assertEquals("11", topTags["01"])
        assertFalse(topTags.containsKey("54"))
        val additional = VietQrParser.parseTlv(requireNotNull(topTags["62"]))
        assertEquals("Ca phe sang", additional["08"])
        assertEquals(VietQrEncoder.crc16Ccitt(payload.dropLast(4)), payload.takeLast(4))
    }

    @Test
    fun `normalizeTransferNote strips Vietnamese diacritics and caps length`() {
        assertEquals("Dong tien dien nuoc", VietQrEncoder.normalizeTransferNote("Đóng tiền điện nước"))
        val longRaw = "Thanh toan don hang rat dai ".repeat(5)
        val normalized = VietQrEncoder.normalizeTransferNote(longRaw)
        assertTrue(normalized.length <= VietQrEncoder.MAX_NOTE_LENGTH)
        assertFalse(normalized.endsWith(" "))
    }
}
