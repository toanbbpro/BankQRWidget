package com.toanbb.bankqrwidget.domain.logic

object BillSplitter {
    fun split(
        totalVnd: Long,
        people: Int,
        roundUpToThousand: Boolean = true
    ): Long {
        if (totalVnd <= 0L || people <= 0) return 0L
        val exactCeil = (totalVnd + people - 1L) / people
        if (!roundUpToThousand || exactCeil < 1000L) return exactCeil
        val remainder = exactCeil % 1000L
        return if (remainder == 0L) exactCeil else exactCeil + (1000L - remainder)
    }

    fun formatVnd(amountVnd: Long): String {
        if (amountVnd <= 0L) return "0 đ"
        val raw = amountVnd.toString()
        val formatted = buildString {
            for (i in raw.indices) {
                append(raw[i])
                val remaining = raw.length - 1 - i
                if (remaining > 0 && remaining % 3 == 0) {
                    append('.')
                }
            }
        }
        return "$formatted đ"
    }

    fun parseAmount(input: String): Long? {
        val digits = input.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return digits.toLongOrNull()?.takeIf { it > 0L }
    }
}
