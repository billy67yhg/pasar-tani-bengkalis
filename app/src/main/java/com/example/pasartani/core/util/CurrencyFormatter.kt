package com.example.pasartani.core.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val rupiahLocale = Locale.forLanguageTag("id-ID")

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(rupiahLocale)
        return formatter.format(amount)
    }

    fun formatRupiah(amount: Long): String = formatRupiah(amount.toDouble())
}
