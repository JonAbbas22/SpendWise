package com.example.expensetracker.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {

    fun format(amount: Double, symbol: String = "$", includeSign: Boolean = false): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val formatter = DecimalFormat("#,##0.00", symbols)
        val absFormatted = formatter.format(abs(amount))
        val prefix = when {
            amount < 0 -> "-$symbol"
            includeSign && amount > 0 -> "+$symbol"
            else -> symbol
        }
        return "$prefix$absFormatted"
    }

    fun formatCompact(amount: Double, symbol: String = "$"): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000 -> String.format(Locale.US, "%s%s%.1fM", sign, symbol, absVal / 1_000_000.0)
            absVal >= 1_000 -> String.format(Locale.US, "%s%s%.1fk", sign, symbol, absVal / 1_000.0)
            else -> String.format(Locale.US, "%s%s%.0f", sign, symbol, absVal)
        }
    }
}
