package com.toanbb.bankqrwidget.domain.qr

import java.text.Normalizer

object VietQrEncoder {
    private const val NAPAS_GUID = "A000000727"
    private const val SERVICE_CODE_ACCOUNT = "QRIBFTTA"
    private const val CURRENCY_VND = "704"
    private const val COUNTRY_VN = "VN"
    const val MAX_NOTE_LENGTH = 50

    fun buildStaticPayload(bankBin: String, accountNumber: String): String {
        return buildDynamicPayload(
            bankBin = bankBin,
            accountNumber = accountNumber,
            amountVnd = null,
            description = null
        )
    }

    fun buildDynamicPayload(
        bankBin: String,
        accountNumber: String,
        amountVnd: Long? = null,
        description: String? = null
    ): String {
        val cleanBin = bankBin.trim()
        require(cleanBin.matches(Regex("^\\d{6}$"))) {
            "Bank BIN must be exactly 6 digits"
        }

        val cleanAccount = normalizeAccountNumber(accountNumber)
        require(cleanAccount.isNotEmpty() && cleanAccount.length <= 25) {
            "Account number must be between 1 and 25 alphanumeric characters"
        }

        val validAmount = amountVnd?.takeIf { it > 0L }
        val cleanNote = description?.let { normalizeTransferNote(it) }?.takeIf { it.isNotEmpty() }
        val isDynamic = validAmount != null

        val beneficiary = tlv("00", cleanBin) + tlv("01", cleanAccount)
        val napasMerchantInfo = tlv("00", NAPAS_GUID) +
            tlv("01", beneficiary) +
            tlv("02", SERVICE_CODE_ACCOUNT)

        val body = buildString {
            append(tlv("00", "01")) // Payload Format Indicator
            append(tlv("01", if (isDynamic) "12" else "11")) // 12 = Dynamic, 11 = Static
            append(tlv("38", napasMerchantInfo)) // Consumer Account Information (NAPAS 24/7)
            append(tlv("53", CURRENCY_VND)) // Transaction Currency: VND
            if (validAmount != null) {
                append(tlv("54", validAmount.toString())) // Transaction Amount
            }
            append(tlv("58", COUNTRY_VN)) // Country Code
            if (cleanNote != null) {
                append(tlv("62", tlv("08", cleanNote))) // Additional Data Field: Purpose of Transaction
            }
            append("6304") // CRC Tag + Length
        }

        return body + crc16Ccitt(body)
    }

    fun normalizeTransferNote(raw: String): String {
        val replaced = raw
            .replace('đ', 'd')
            .replace('Đ', 'D')
        val decomposed = Normalizer.normalize(replaced, Normalizer.Form.NFD)
        val stripped = decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return stripped
            .replace(Regex("[^A-Za-z0-9 .,-/]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(MAX_NOTE_LENGTH)
            .trimEnd()
    }

    fun normalizeAccountNumber(raw: String): String {
        return raw.trim()
            .replace(Regex("[\\s-]"), "")
            .uppercase()
            .filter { it.isLetterOrDigit() }
    }

    fun tlv(tag: String, value: String): String {
        val length = value.length.toString().padStart(2, '0')
        return "$tag$length$value"
    }

    /**
     * Computes CRC-16/CCITT-FALSE (polynomial 0x1021, initial value 0xFFFF).
     */
    fun crc16Ccitt(input: String): String {
        var crc = 0xFFFF
        val bytes = input.toByteArray(Charsets.UTF_8)
        for (byte in bytes) {
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return crc.toString(16).uppercase().padStart(4, '0')
    }
}
