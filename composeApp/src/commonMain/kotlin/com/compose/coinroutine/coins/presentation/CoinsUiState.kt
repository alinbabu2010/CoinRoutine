package com.compose.coinroutine.coins.presentation

import androidx.compose.runtime.Stable
import org.jetbrains.compose.resources.StringResource

@Stable
data class CoinsUiState(
    val error: StringResource? = null,
    val coins: List<CoinUiModel> = emptyList(),
)