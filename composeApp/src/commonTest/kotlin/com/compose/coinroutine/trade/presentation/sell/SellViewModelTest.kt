package com.compose.coinroutine.trade.presentation.sell

import app.cash.turbine.test
import com.compose.coinroutine.coins.data.FakeCoinRepository
import com.compose.coinroutine.coins.domain.usecase.GetCoinDetailUseCase
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.formatFiat
import com.compose.coinroutine.core.util.toUiText
import com.compose.coinroutine.trade.data.FakeTradePortfolioRepository
import com.compose.coinroutine.trade.domain.SellCoinUseCase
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
class SellViewModelTest {

    private lateinit var fakeCoinRepository: FakeCoinRepository
    private lateinit var fakePortfolioRepository: FakeTradePortfolioRepository
    private lateinit var viewModel: SellViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeCoinRepository = FakeCoinRepository()
        fakePortfolioRepository = FakeTradePortfolioRepository()
        // Set an existing coin in portfolio so the sell flow can proceed
        fakePortfolioRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)
        viewModel = SellViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            sellCoinUseCase = SellCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Coin details are loaded with available fiat amount when portfolio coin exists`() =
        runTest {
            // existingPortfolioCoin: 10 units at price 50000 → available = 10 * 50000 = 500000
            val expectedAvailableFiat =
                FakeTradePortfolioRepository.existingPortfolioCoin.ownedAmountInUnit *
                        FakeCoinRepository.coinItemDto.price.toDouble()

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
                    "Available: ${formatFiat(expectedAvailableFiat)}",
                    state.availableAmount
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `State has no coin and no loading when portfolio coin is null`() = runTest {
        fakePortfolioRepository.setExistingCoin(null)
        val vmWithNullCoin = SellViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            sellCoinUseCase = SellCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithNullCoin.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.coin)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is set when portfolio coin fetch fails`() = runTest {
        fakePortfolioRepository.setGetPortfolioCoinError(DataError.Remote.SERVER)
        val vmWithError = SellViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            sellCoinUseCase = SellCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithError.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.coin)
            assertEquals(DataError.Remote.SERVER.toUiText(), state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is set when coin detail fetch fails`() = runTest {
        fakeCoinRepository.setCoinDetailResult(Result.Failure(DataError.Remote.REQUEST_TIMEOUT))
        val vmWithError = SellViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            sellCoinUseCase = SellCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithError.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.coin)
            assertEquals(DataError.Remote.REQUEST_TIMEOUT.toUiText(), state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Amount is updated in state when onAmountChange is called`() = runTest {
        viewModel.state.test {
            awaitItem() // loaded

            viewModel.onAmountChange("300")
            val updatedState = awaitItem()
            assertEquals("300", updatedState.amount)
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
    fun `SellSuccess event is emitted when sell succeeds`() = runTest {
        viewModel.state.test {
            awaitItem() // coin loaded, _state.value.coin is now set

            viewModel.onAmountChange("200")
            awaitItem() // amount state update

            viewModel.onSellClicked()
            cancelAndIgnoreRemainingEvents()
        }

        viewModel.events.test {
            val event = awaitItem()
            assertTrue(event is SellEvents.SellSuccess)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is set in state when sell fails due to insufficient funds`() = runTest {
        // existingPortfolioCoin has 10 units; trying to sell more than available
        viewModel.state.test {
            awaitItem() // coin loaded

            viewModel.onAmountChange("999999") // more than owned
            awaitItem() // amount updated

            viewModel.onSellClicked()
            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals(DataError.Local.INSUFFICIENT_FUNDS.toUiText(), errorState.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onSellClicked does nothing when coin is not loaded`() = runTest {
        fakePortfolioRepository.setExistingCoin(null)
        val vmWithNullCoin = SellViewModel(
            getCoinDetailUseCase = GetCoinDetailUseCase(fakeCoinRepository),
            portfolioRepository = fakePortfolioRepository,
            sellCoinUseCase = SellCoinUseCase(fakePortfolioRepository),
            coinId = "fake-coin-id"
        )

        vmWithNullCoin.onSellClicked() // should return early due to null coin

        vmWithNullCoin.events.test {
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

            viewModel.onAmountChange("500")
            val secondUpdate = awaitItem()
            assertEquals("500", secondUpdate.amount)

            cancelAndIgnoreRemainingEvents()
        }
    }
}