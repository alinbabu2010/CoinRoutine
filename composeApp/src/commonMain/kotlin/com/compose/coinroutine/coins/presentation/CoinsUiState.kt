package com.compose.coinroutine.coins.presentation

import androidx.compose.runtime.Stable
import org.jetbrains.compose.resources.StringResource

@Stable
data class CoinsUiState(
    val isLoading: Boolean = false,
    val error: StringResource? = null,
    val coins: List<CoinUiModel> = emptyList(),
    val chartUiState: CoinChartUiState? = null,
)

@Stable
data class CoinChartUiState(
    val sparkLine: List<Double> = emptyList(),
    val isLoading: Boolean = false,
    val coinName: String = "",
)