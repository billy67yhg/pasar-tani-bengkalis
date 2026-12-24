package com.example.pasartani.core.util

import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyFormatterTest {
    @Test
    fun formatRupiah_formatsZeroAndPositiveValues() {
        val zeroResult = CurrencyFormatter.formatRupiah(0)
        val valueResult = CurrencyFormatter.formatRupiah(150000L)

        assertTrue(zeroResult.contains("0"))
        assertTrue(valueResult.contains("150"))
    }
}
