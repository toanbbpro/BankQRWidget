package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.BillSplitter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BillSplitterTest {
    @Test
    fun `split handles invalid inputs`() {
        assertEquals(0L, BillSplitter.split(0L, 3))
        assertEquals(0L, BillSplitter.split(-1000L, 2))
        assertEquals(0L, BillSplitter.split(100_000L, 0))
        assertEquals(0L, BillSplitter.split(100_000L, -2))
    }

    @Test
    fun `split calculates even and rounded shares accurately`() {
        assertEquals(100_000L, BillSplitter.split(300_000L, 3, roundUpToThousand = true))
        assertEquals(34_000L, BillSplitter.split(100_000L, 3, roundUpToThousand = true))
        assertEquals(33_334L, BillSplitter.split(100_000L, 3, roundUpToThousand = false))
        assertEquals(500L, BillSplitter.split(1_000L, 2, roundUpToThousand = true))
        assertEquals(334L, BillSplitter.split(1_000L, 3, roundUpToThousand = true))
    }

    @Test
    fun `formatVnd formats dot-separated currency strings`() {
        assertEquals("0 đ", BillSplitter.formatVnd(0L))
        assertEquals("500 đ", BillSplitter.formatVnd(500L))
        assertEquals("1.000 đ", BillSplitter.formatVnd(1_000L))
        assertEquals("150.000 đ", BillSplitter.formatVnd(150_000L))
        assertEquals("12.345.678 đ", BillSplitter.formatVnd(12_345_678L))
    }

    @Test
    fun `parseAmount extracts positive digits`() {
        assertNull(BillSplitter.parseAmount(""))
        assertNull(BillSplitter.parseAmount("abc"))
        assertNull(BillSplitter.parseAmount("0"))
        assertEquals(150_000L, BillSplitter.parseAmount("150.000 đ"))
    }
}
