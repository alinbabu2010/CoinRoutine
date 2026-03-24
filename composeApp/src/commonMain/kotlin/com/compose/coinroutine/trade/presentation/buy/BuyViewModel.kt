package com.compose.coinroutine.trade.presentation.buy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.compose.coinroutine.coins.domain.usecase.GetCoinDetailUseCase
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.toUiText
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import com.compose.coinroutine.trade.domain.BuyCoinUseCase
import com.compose.coinroutine.trade.presentation.common.TradeState
import com.compose.coinroutine.trade.presentation.common.UiTradeCoinItem
import com.compose.coinroutine.trade.presentation.mapper.toCoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class BuyViewModel(
    private val getCoinDetailUseCase: GetCoinDetailUseCase,
    private val portfolioRepository: PortfolioRepository,
    private val buyCoinUseCase: BuyCoinUseCase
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
        val balance = portfolioRepository.cashBalanceFlow().first()
        getCoinDetails(balance)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TradeState(isLoading = true)
    )

    private suspend fun getCoinDetails(balance: Double) {
        when (val coinResponse = getCoinDetailUseCase(tempCoinId)) {
            is Result.Success -> {
                val coinData = coinResponse.data
                val coin = coinData.coin
                _state.value = TradeState(
                    isLoading = false,
                    availableAmount = "Available: ${formatFiat(balance)}",
                    coin = UiTradeCoinItem(
                        id = coin.id,
                        name = coin.name,
                        symbol = coin.symbol,
                        iconUrl = coin.iconUrl,
                        price = coinData.price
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

    fun onBuyClicked() {
        val tradeCoin = _state.value.coin ?: return
        viewModelScope.launch {
            when (val response = buyCoinUseCase(
                coin = tradeCoin.toCoin(),
                amountInFiat = _amount.value.toDouble(),
                price = tradeCoin.price
            )) {
                is Result.Success -> {
                    // TODO: Navigate to next screen with event
                }

                is Result.Failure -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = response.error.toUiText()
                        )
                    }
                }
            }
        }
    }

}