package com.compose.coinroutine.portfolio.presentation

import app.cash.turbine.test
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.util.formatCoinUnit
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.formatPercentage
import com.compose.coinroutine.core.util.toUiText
import com.compose.coinroutine.portfolio.data.FakePortfolioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PortfolioViewModelTest {

    private lateinit var viewModel: PortfolioViewModel
    private lateinit var portfolioRepository: FakePortfolioRepository

    @BeforeTest
    fun setup() {
        portfolioRepository = FakePortfolioRepository()
        viewModel = PortfolioViewModel(
            portfolioRepository = portfolioRepository,
            coroutineDispatcher = Dispatchers.Unconfined
        )
    }

    @Test
    fun `State and portfolio coins are properly combined`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertTrue(initialState.coins.isEmpty())

            val portfolioCoin = FakePortfolioRepository.portfolioCoin
            portfolioRepository.savePortfolioCoin(portfolioCoin)

            awaitItem() // Ignore the first emission which is the loading state
            val updatedState = awaitItem()
            assertTrue(updatedState.coins.isNotEmpty())
            assertFalse(updatedState.isLoading)
            assertEquals(
                expected = FakePortfolioRepository.portfolioCoin.coin.id,
                actual = updatedState.coins.first().id
            )
        }
    }

    @Test
    fun `Portfolio value update when new coin is added`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(initialState.portfolioValue, formatFiat(10000.0))

            val portfolioCoin = FakePortfolioRepository.portfolioCoin.copy(
                ownedAmountInFiat = 1000.0,
                ownedAmountInUnit = 50.0
            )
            portfolioRepository.savePortfolioCoin(portfolioCoin)
            val updatedState = awaitItem()
            assertEquals(formatFiat(11000.0), updatedState.portfolioValue)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Loading state and error message update on failure`() = runTest {
        viewModel.uiState.test {
            skipItems(1) // Skip initial loading state
            portfolioRepository.simulateError()
            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals(DataError.Remote.SERVER.toUiText(), errorState.error)
        }
    }

    @Test
    fun `Initial cash balance is correctly reflected in state`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(formatFiat(FakePortfolioRepository.CASH_BALANCE), initialState.cashBalance)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Show buy button is false initially and true after coins are added`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.showBuyButton)

            portfolioRepository.savePortfolioCoin(FakePortfolioRepository.portfolioCoin)
            awaitItem() // emission from portfolioValue change
            val updatedState = awaitItem() // emission from coin list change
            assertTrue(updatedState.showBuyButton)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Show buy button reverts to false when all coins are removed`() = runTest {
        portfolioRepository.savePortfolioCoin(FakePortfolioRepository.portfolioCoin)

        viewModel.uiState.test {
            val withCoinState = awaitItem()
            assertTrue(withCoinState.showBuyButton)

            portfolioRepository.removeCoinFromPortfolio(FakePortfolioRepository.coin.id)
            val afterRemoveState = awaitItem()
            assertFalse(afterRemoveState.showBuyButton)
            assertTrue(afterRemoveState.coins.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Coin fields are correctly mapped to UI model`() = runTest {
        viewModel.uiState.test {
            awaitItem()

            val portfolioCoin = FakePortfolioRepository.portfolioCoin
            portfolioRepository.savePortfolioCoin(portfolioCoin)
            awaitItem() // emission from portfolioValue change
            val updatedState = awaitItem()

            val coinItem = updatedState.coins.first()
            assertEquals(portfolioCoin.coin.id, coinItem.id)
            assertEquals(portfolioCoin.coin.name, coinItem.name)
            assertEquals(portfolioCoin.coin.iconUrl, coinItem.iconUrl)
            assertEquals(formatFiat(portfolioCoin.ownedAmountInFiat), coinItem.amountInFiatText)
            assertEquals(
                formatCoinUnit(portfolioCoin.ownedAmountInUnit, portfolioCoin.coin.symbol),
                coinItem.amountInUnitText
            )
            assertEquals(
                formatPercentage(portfolioCoin.performancePercent),
                coinItem.performancePercentText
            )
            assertTrue(coinItem.isPositive) // performancePercent = 10.0
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Coin with negative performance has isPositive false`() = runTest {
        viewModel.uiState.test {
            awaitItem()

            val negativeCoin = FakePortfolioRepository.portfolioCoin.copy(performancePercent = -5.0)
            portfolioRepository.savePortfolioCoin(negativeCoin)
            awaitItem() // emission from portfolioValue change
            val updatedState = awaitItem()

            assertFalse(updatedState.coins.first().isPositive)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Cash balance in state updates when balance changes`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(formatFiat(FakePortfolioRepository.CASH_BALANCE), initialState.cashBalance)

            portfolioRepository.updateCashBalance(5000.0)
            val updatedState = awaitItem()
            assertEquals(formatFiat(5000.0), updatedState.cashBalance)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is cleared when data loads successfully after failure`() = runTest {
        viewModel.uiState.test {
            skipItems(1)
            portfolioRepository.simulateError()
            val errorState = awaitItem()
            println(errorState)
            assertEquals(DataError.Remote.SERVER.toUiText(), errorState.error)

            portfolioRepository.savePortfolioCoin(FakePortfolioRepository.portfolioCoin)
            val recoveredState = awaitItem()
            assertNull(recoveredState.error)
            assertFalse(recoveredState.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

}