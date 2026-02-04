package com.compose.coinroutine.coins.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.compose.coinroutine.coins.domain.model.CoinModel
import com.compose.coinroutine.coins.domain.usecase.GetCoinPriceHistoryUseCase
import com.compose.coinroutine.coins.domain.usecase.GetCoinsListUseCase
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.formatPercentage
import com.compose.coinroutine.core.util.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class CoinsListViewModel(
    private val getCoinsListUseCase: GetCoinsListUseCase,
    private val getCoinPriceHistoryUseCase: GetCoinPriceHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoinsUiState())
    val uiState = _uiState
        .onStart { getAllCoins() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CoinsUiState(isLoading = true)
        )

    private suspend fun getAllCoins() {
        when (val response = getCoinsListUseCase()) {
            is Result.Success -> {
                _uiState.update { coinUiState ->
                    val coins = response.data.map { it.toCoinUiModel() }
                    coinUiState.copy(coins = coins, error = null)
                }
            }

            is Result.Failure -> {
                _uiState.update {
                    it.copy(
                        coins = emptyList(),
                        error = response.error.toUiText()
                    )
                }
            }
        }
    }

    private fun CoinModel.toCoinUiModel() = CoinUiModel(
        id = this.coin.id,
        name = this.coin.name,
        symbol = this.coin.symbol,
        iconUrl = this.coin.iconUrl,
        formattedPrice = formatFiat(this.price),
        formattedChange = formatPercentage(this.change),
        isPositive = this.change >= 0
    )

    fun onCoinLongPressed(coinId: String) {
        _uiState.update {
            it.copy(chartUiState = CoinChartUiState(isLoading = true))
        }

        viewModelScope.launch {
            when (val response = getCoinPriceHistoryUseCase(coinId)) {
                is Result.Success -> {
                    val sparkLine = response.data.sortedBy { it.timestamp }.map { it.price }
                    val coinName = _uiState.value.coins.firstOrNull { it.id == coinId }?.name ?: ""
                    _uiState.update { coinUiState ->
                        coinUiState.copy(
                            chartUiState = CoinChartUiState(
                                sparkLine = sparkLine,
                                isLoading = false,
                                coinName = coinName
                            )
                        )
                    }
                }

                is Result.Failure -> {
                    _uiState.update {
                        it.copy(chartUiState = CoinChartUiState(isLoading = false))
                    }
                }
            }
        }
    }

    fun onDismissChart() {
        _uiState.update {
            it.copy(chartUiState = null)
        }
    }

}