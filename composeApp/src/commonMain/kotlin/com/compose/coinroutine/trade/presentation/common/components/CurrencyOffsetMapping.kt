package com.compose.coinroutine.trade.presentation.common.components

import androidx.compose.ui.text.input.OffsetMapping

class CurrencyOffsetMapping(originalText: String, formattedText: String) : OffsetMapping {

    private val originalLength = originalText.length
    private val indexes = findDigitIndexes(originalText, formattedText)

    override fun originalToTransformed(offset: Int): Int {
        if (offset >= originalLength) {
            return indexes.last() + 1
        }
        return indexes[offset]
    }

    override fun transformedToOriginal(offset: Int): Int {
        return indexes.indexOfFirst { it >= offset }.takeIf { it != -1 } ?: originalLength
    }

    private fun findDigitIndexes(originalText: String, formattedText: String): List<Int> {
        val digitIndexes = mutableListOf<Int>()
        var currentIndex = 0
        for (digit in originalText) {
            val index = formattedText.indexOf(digit, currentIndex)
            if (index != -1) {
                digitIndexes.add(index)
                currentIndex = index + 1
            } else {
                return emptyList() // If any digit is not found, return an empty list
            }
        }
        return digitIndexes
    }


}