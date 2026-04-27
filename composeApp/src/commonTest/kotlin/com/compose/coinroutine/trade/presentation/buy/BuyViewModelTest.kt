package com.compose.coinroutine.trade.presentation.buy

import app.cash.turbine.test
import com.compose.coinroutine.coins.data.FakeCoinRepository
import com.compose.coinroutine.coins.domain.usecase.GetCoinDetailUseCase
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.toUiText
import com.compose.coinroutine.trade.data.FakeTradePortfolioRepository
import com.compose.coinroutine.trade.domain.BuyCoinUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BuyViewModelTest {

    private lateinit var fakeCoinRepository: FakeCoinRepository
    private lateinit var fakePortfolioRepository: FakeTradePortfolioRepository
    private lateinit var viewModel: BuyViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeCoinRepository = FakeCoinRepository()
        fakePortfolioRepository = FakeTradePortfolioRepository()
        viewModel = BuyViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            buyCoinUseCase = BuyCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Coin details and available balance are loaded on init`() = runTest {
        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.error)
            assertNotNull(state.coin)
            assertEquals("fake-coin-id", state.coin.id)
            assertEquals("Bitcoin", state.coin.name)
            assertEquals("BTC", state.coin.symbol)
            assertEquals(50000.0, state.coin.price)
            assertEquals(
                "Available: ${formatFiat(FakeTradePortfolioRepository.INITIAL_CASH_BALANCE)}",
                state.availableAmount
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is set when coin detail fetch fails`() = runTest {
        fakeCoinRepository.setCoinDetailResult(Result.Failure(DataError.Remote.NO_INTERNET))
        val vmWithError = BuyViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            buyCoinUseCase = BuyCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithError.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.coin)
            assertEquals(DataError.Remote.NO_INTERNET.toUiText(), state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Amount is updated in state when onAmountChange is called`() = runTest {
        viewModel.state.test {
            awaitItem() // loaded state

            viewModel.onAmountChange("500")
            val updatedState = awaitItem()
            assertEquals("500", updatedState.amount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Amount is empty string initially`() = runTest {
        viewModel.state.test {
            val loadedState = awaitItem()
            assertEquals("", loadedState.amount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `BuySuccess event is emitted when buy succeeds`() = runTest {
        // Subscribe to state to trigger onStart and load coin details
        viewModel.state.test {
            awaitItem() // coin loaded, _state.value.coin is now set

            viewModel.onAmountChange("500")
            awaitItem() // amount state update

            viewModel.onBuyClicked()
            cancelAndIgnoreRemainingEvents()
        }

        viewModel.events.test {
            val event = awaitItem()
            assertTrue(event is BuyEvents.BuySuccess)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is set in state when buy fails due to insufficient funds`() = runTest {
        fakePortfolioRepository.setCashBalance(10.0)
        val vmWithLowBalance = BuyViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            buyCoinUseCase = BuyCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithLowBalance.state.test {
            awaitItem() // coin loaded

            vmWithLowBalance.onAmountChange("500")
            awaitItem() // amount updated

            vmWithLowBalance.onBuyClicked()
            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals(DataError.Local.INSUFFICIENT_FUNDS.toUiText(), errorState.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onBuyClicked does nothing when coin is not loaded`() = runTest {
        // Don't subscribe to state, so onStart never runs and coin is never loaded
        viewModel.onBuyClicked() // should return early due to null coin

        viewModel.events.test {
            // No event should be emitted
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Multiple amount changes are reflected in state`() = runTest {
        viewModel.state.test {
            awaitItem() // loaded

            viewModel.onAmountChange("100")
            val firstUpdate = awaitItem()
            assertEquals("100", firstUpdate.amount)

            viewModel.onAmountChange("200")
            val secondUpdate = awaitItem()
            assertEquals("200", secondUpdate.amount)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Available amount reflects current cash balance`() = runTest {
        fakePortfolioRepository.setCashBalance(5000.0)
        val vmWithCustomBalance = BuyViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            buyCoinUseCase = BuyCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithCustomBalance.state.test {
            val state = awaitItem()
            assertEquals("Available: ${formatFiat(5000.0)}", state.availableAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }
}