package com.toanbb.bankqrwidget.domain.qr

object VietQrEncoder {
    private const val NAPAS_GUID = "A000000727"
    private const val SERVICE_CODE_ACCOUNT = "QRIBFTTA"
    private const val CURRENCY_VND = "704"
    private const val COUNTRY_VN = "VN"

    fun buildStaticPayload(bankBin: String, accountNumber: String): String {
        val cleanBin = bankBin.trim()
        require(cleanBin.matches(Regex("^\\d{6}$"))) {
            "Bank BIN must be exactly 6 digits"
        }

        val cleanAccount = normalizeAccountNumber(accountNumber)
        require(cleanAccount.isNotEmpty() && cleanAccount.length <= 25) {
            "Account number must be between 1 and 25 alphanumeric characters"
        }

        val beneficiary = tlv("00", cleanBin) + tlv("01", cleanAccount)
        val napasMerchantInfo = tlv("00", NAPAS_GUID) +
            tlv("01", beneficiary) +
            tlv("02", SERVICE_CODE_ACCOUNT)

        val body = buildString {
            append(tlv("00", "01")) // Payload Format Indicator
            append(tlv("01", "11")) // Point of Initiation Method: Static
            append(tlv("38", napasMerchantInfo)) // Consumer Account Information (NAPAS 24/7)
            append(tlv("53", CURRENCY_VND)) // Transaction Currency: VND
            append(tlv("58", COUNTRY_VN)) // Country Code
            append("6304") // CRC Tag + Length
        }

        return body + crc16Ccitt(body)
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
