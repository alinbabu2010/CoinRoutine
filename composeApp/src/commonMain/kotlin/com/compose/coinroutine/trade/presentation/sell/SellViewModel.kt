package com.compose.coinroutine.trade.presentation.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.compose.coinroutine.coins.domain.usecase.GetCoinDetailUseCase
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.toUiText
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import com.compose.coinroutine.trade.domain.SellCoinUseCase
import com.compose.coinroutine.trade.presentation.common.TradeState
import com.compose.coinroutine.trade.presentation.common.UiTradeCoinItem
import com.compose.coinroutine.trade.presentation.mapper.toCoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SellViewModel(
    private val getCoinDetailUseCase: GetCoinDetailUseCase,
    private val portfolioRepository: PortfolioRepository,
    private val sellCoinUseCase: SellCoinUseCase
) : ViewModel() {

    private val tempCoinId =
        "1" // Removed later after implementing navigation and passing coinId as argument

    private val _amount = MutableStateFlow("")
    private val _state = MutableStateFlow(TradeState())
    val state = combine(
        _state,
        _amount
    ) { state, amount ->
        state.copy(amount = amount)
    }.onStart {
        when (val portfolioCoinResponse = portfolioRepository.getPortfolioCoin(tempCoinId)) {
            is Result.Success -> {
                portfolioCoinResponse.data?.ownedAmountInUnit?.let { balance ->
                    getCoinDetails(balance)
                }
            }

            is Result.Failure -> {
                _state.value = TradeState(
                    isLoading = false,
                    error = portfolioCoinResponse.error.toUiText()
                )
            }
        }

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TradeState(isLoading = true)
    )

    private suspend fun getCoinDetails(ownedAmountInUnit: Double) {
        when (val coinResponse = getCoinDetailUseCase(tempCoinId)) {
            is Result.Success -> {
                val availableAmountInFiat = ownedAmountInUnit * coinResponse.data.price
                _state.value = TradeState(
                    isLoading = false,
                    availableAmount = "Available: ${formatFiat(availableAmountInFiat)}",
                    coin = UiTradeCoinItem(
                        id = coinResponse.data.coin.id,
                        name = coinResponse.data.coin.name,
                        symbol = coinResponse.data.coin.symbol,
                        iconUrl = coinResponse.data.coin.iconUrl,
                        price = coinResponse.data.price
                    )
                )
            }

            is Result.Failure -> {
                _state.value = TradeState(
                    isLoading = false,
                    error = coinResponse.error.toUiText()
                )
            }
        }
    }

    fun onAmountChange(newAmount: String) {
        _amount.value = newAmount
    }

    fun onSellClicked() {
        val tradeCoin = _state.value.coin ?: return
        viewModelScope.launch {
            val sellCoinResponse = sellCoinUseCase(
                coin = tradeCoin.toCoin(),
                amountInFiat = _amount.value.toDouble(),
                price = tradeCoin.price
            )
            when (sellCoinResponse) {
                is Result.Success -> {
                    // TODO: Navigate to next screen with event
                }

                is Result.Failure -> {
                    _state.value = TradeState(
                        isLoading = false,
                        error = sellCoinResponse.error.toUiText()
                    )
                }
            }
        }
    }

}