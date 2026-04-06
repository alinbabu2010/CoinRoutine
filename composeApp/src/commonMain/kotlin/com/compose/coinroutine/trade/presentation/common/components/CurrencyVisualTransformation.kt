package com.compose.coinroutine.trade.presentation.common.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.compose.coinroutine.core.util.formatFiat

class CurrencyVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text.trim()
        if (originalText.isEmpty() || !originalText.isNumeric()) {
            return TransformedText(text, offsetMapping = OffsetMapping.Identity)
        }
        val formattedText = formatFiat(
            amount = originalText.toDouble(),
            showDecimal = false
        )
        return TransformedText(
            text = AnnotatedString(formattedText),
            offsetMapping = CurrencyOffsetMapping(
                originalText = originalText,
                formattedText = formattedText
            )
        )
    }

    private fun String.isNumeric(): Boolean {
        return this.all { it.isDigit() }
    }

}