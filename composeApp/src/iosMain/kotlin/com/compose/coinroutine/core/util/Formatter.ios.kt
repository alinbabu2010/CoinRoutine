package com.compose.coinroutine.core.util

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle

actual fun formatFiat(amount: Double, showDecimal: Boolean): String {
    val numberFormatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterDecimalStyle
        groupingSeparator = ","
        usesGroupingSeparator = true

        when {
            !showDecimal -> {
                minimumFractionDigits = 0.toULong()
                maximumFractionDigits = 0.toULong()
            }

            amount >= 0.01 -> {
                minimumFractionDigits = 2.toULong()
                maximumFractionDigits = 2.toULong()
            }

            else -> {
                minimumFractionDigits = 8.toULong()
                maximumFractionDigits = 8.toULong()
            }
        }
    }

    val formattedAmount = numberFormatter.stringFromNumber(NSNumber(amount))
    return formattedAmount?.let { "$$formattedAmount" } ?: ""
}

actual fun formatCoinUnit(amount: Double, symbol: String): String {
    val numberFormatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterDecimalStyle
        groupingSeparator = ","
        usesGroupingSeparator = true
        minimumFractionDigits = 8.toULong()
        maximumFractionDigits = 8.toULong()
    }

    val formattedAmount = numberFormatter.stringFromNumber(NSNumber(amount))
    return formattedAmount?.let { "$it $symbol" } ?: ""
}

actual fun formatPercentage(percentage: Double): String {
    val prefix = if (percentage > 0) "+" else ""
    val numberFormatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterDecimalStyle
        groupingSeparator = ","
        usesGroupingSeparator = true
        minimumFractionDigits = 2.toULong()
        maximumFractionDigits = 2.toULong()
    }

    val formattedPercentage = numberFormatter.stringFromNumber(NSNumber(percentage))
    return formattedPercentage?.let { "$prefix$it %" } ?: ""
}