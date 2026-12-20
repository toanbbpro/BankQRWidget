package com.toanbb.bankqrwidget.domain.qr

data class ParsedVietQr(
    val bankBin: String?,
    val accountNumber: String?,
    val rawPayload: String
)

object VietQrParser {
    private const val NAPAS_GUID = "A000000727"

    fun parse(rawPayload: String): ParsedVietQr {
        val trimmed = rawPayload.trim()
        if (trimmed.isEmpty()) {
            return ParsedVietQr(null, null, "")
        }

        val topTags = parseTlv(trimmed)
        val merchantInfoRaw = topTags["38"] ?: return ParsedVietQr(null, null, trimmed)
        val merchantTags = parseTlv(merchantInfoRaw)
        val guid = merchantTags["00"]
        if (guid != NAPAS_GUID) {
            return ParsedVietQr(null, null, trimmed)
        }

        val beneficiaryRaw = merchantTags["01"] ?: return ParsedVietQr(null, null, trimmed)
        val beneficiaryTags = parseTlv(beneficiaryRaw)
        val bin = beneficiaryTags["00"]?.takeIf { it.matches(Regex("^\\d{6}$")) }
        val account = beneficiaryTags["01"]?.takeIf { it.isNotBlank() }

        return ParsedVietQr(
            bankBin = bin,
            accountNumber = account,
            rawPayload = trimmed
        )
    }

    internal fun parseTlv(data: String): Map<String, String> {
        val result = LinkedHashMap<String, String>()
        var index = 0
        while (index + 4 <= data.length) {
            val tag = data.substring(index, index + 2)
            val lengthStr = data.substring(index + 2, index + 4)
            val length = lengthStr.toIntOrNull() ?: break
            val valueStart = index + 4
            val valueEnd = valueStart + length
            if (valueEnd > data.length) break
            result[tag] = data.substring(valueStart, valueEnd)
            index = valueEnd
        }
        return result
    }
}
