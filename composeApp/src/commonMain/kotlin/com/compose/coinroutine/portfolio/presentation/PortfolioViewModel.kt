package com.compose.coinroutine.portfolio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.formatCoinUnit
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.formatPercentage
import com.compose.coinroutine.core.util.toUiText
import com.compose.coinroutine.portfolio.domain.model.PortfolioCoinModel
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

class PortfolioViewModel(
    private val portfolioRepository: PortfolioRepository,
    coroutineDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(PortfolioState(isLoading = true))
    val uiState: StateFlow<PortfolioState> = combine(
        _uiState,
        portfolioRepository.getAllPortfolioCoinsFlow(),
        portfolioRepository.totalBalanceFlow(),
        portfolioRepository.cashBalanceFlow()
    ) { currentState, portfolioCoinsResult, totalBalanceResult, cashBalance ->

        when (portfolioCoinsResult) {
            is Result.Success -> {
                handleSuccessState(
                    currentState = currentState,
                    portfolioCoins = portfolioCoinsResult.data,
                    totalBalanceResult = totalBalanceResult,
                    cashBalance = cashBalance
                )
            }

            is Result.Failure -> {
                handleFailureState(currentState, portfolioCoinsResult.error)
            }
        }

    }.onStart {
        portfolioRepository.initializeBalance()
    }.flowOn(coroutineDispatcher).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PortfolioState(isLoading = true)
    )


    private fun handleSuccessState(
        currentState: PortfolioState,
        portfolioCoins: List<PortfolioCoinModel>,
        totalBalanceResult: Result<Double, DataError>,
        cashBalance: Double
    ): PortfolioState {

        val portfolioValue = when (totalBalanceResult) {
            is Result.Success -> formatFiat(totalBalanceResult.data)
            is Result.Failure -> formatFiat(0.0)
        }
        return currentState.copy(
            coins = portfolioCoins.map { it.toPortfolioUiCoinItem() },
            portfolioValue = portfolioValue,
            cashBalance = formatFiat(cashBalance),
            showBuyButton = portfolioCoins.isNotEmpty(),
            isLoading = false,
            error = null
        )

    }

    private fun handleFailureState(currentState: PortfolioState, error: DataError): PortfolioState {
        return currentState.copy(
            isLoading = false,
            error = error.toUiText()
        )
    }

    private fun PortfolioCoinModel.toPortfolioUiCoinItem(): PortfolioUiCoinItem {
        return PortfolioUiCoinItem(
            id = coin.id,
            name = coin.name,
            iconUrl = coin.iconUrl,
            amountInUnitText = formatCoinUnit(ownedAmountInUnit, coin.symbol),
            amountInFiatText = formatFiat(ownedAmountInFiat),
            performancePercentText = formatPercentage(performancePercent),
            isPositive = performancePercent >= 0
        )
    }

}

