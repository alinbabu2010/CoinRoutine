package com.compose.coinroutine.coins.presentation

import app.cash.turbine.test
import com.compose.coinroutine.coins.data.FakeCoinRepository
import com.compose.coinroutine.coins.data.remote.dto.CoinData
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryData
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinPriceDto
import com.compose.coinroutine.coins.domain.usecase.GetCoinPriceHistoryUseCase
import com.compose.coinroutine.coins.domain.usecase.GetCoinsListUseCase
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.util.toUiText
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
class CoinsListViewModelTest {

    private lateinit var fakeCoinRepository: FakeCoinRepository
    private lateinit var viewModel: CoinsListViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeCoinRepository = FakeCoinRepository()
        viewModel = CoinsListViewModel(
            getCoinsListUseCase = GetCoinsListUseCase(fakeCoinRepository),
            getCoinPriceHistoryUseCase = GetCoinPriceHistoryUseCase(fakeCoinRepository)
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Coins are loaded and mapped to UI model on success`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.error)
            assertEquals(1, state.coins.size)
            val coin = state.coins.first()
            assertEquals("fake-coin-id", coin.id)
            assertEquals("Bitcoin", coin.name)
            assertEquals("BTC", coin.symbol)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isPositive is true when coin change is positive`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.coins.first().isPositive) // change = 2.5 > 0
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isPositive is false when coin change is negative`() = runTest {
        fakeCoinRepository.setCoinsResult(
            Result.Success(
                FakeCoinRepository.defaultCoinResponse.copy(
                    data = CoinData(coins = listOf(FakeCoinRepository.coinItemDto.copy(change = "-3.5")))
                )
            )
        )
        val vmWithNegativeCoin = CoinsListViewModel(
            getCoinsListUseCase = GetCoinsListUseCase(fakeCoinRepository),
            getCoinPriceHistoryUseCase = GetCoinPriceHistoryUseCase(fakeCoinRepository)
        )

        vmWithNegativeCoin.uiState.test {
            val state = awaitItem()
            assertFalse(state.coins.first().isPositive)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Error is set and coins are empty on repository failure`() = runTest {
        fakeCoinRepository.setCoinsResult(Result.Failure(DataError.Remote.NO_INTERNET))
        val vmWithError = CoinsListViewModel(
            getCoinsListUseCase = GetCoinsListUseCase(fakeCoinRepository),
            getCoinPriceHistoryUseCase = GetCoinPriceHistoryUseCase(fakeCoinRepository)
        )

        vmWithError.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals(DataError.Remote.NO_INTERNET.toUiText(), state.error)
            assertTrue(state.coins.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Coins list is empty when repository returns no coins`() = runTest {
        fakeCoinRepository.setCoinsResult(
            Result.Success(
                FakeCoinRepository.defaultCoinResponse.copy(
                    data = CoinData(coins = emptyList())
                )
            )
        )
        val vmWithEmpty = CoinsListViewModel(
            getCoinsListUseCase = GetCoinsListUseCase(fakeCoinRepository),
            getCoinPriceHistoryUseCase = GetCoinPriceHistoryUseCase(fakeCoinRepository)
        )

        vmWithEmpty.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.error)
            assertTrue(state.coins.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Chart enters loading state when coin is long pressed`() = runTest {
        viewModel.uiState.test {
            awaitItem() // wait for coins to load

            viewModel.onCoinLongPressed("fake-coin-id")

            val chartLoadingState = awaitItem()
            assertNotNull(chartLoadingState.chartUiState)
            assertTrue(chartLoadingState.chartUiState.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Chart is populated with sorted price history on successful long press`() = runTest {
        viewModel.uiState.test {
            awaitItem() // wait for coins to load

            viewModel.onCoinLongPressed("fake-coin-id")
            skipItems(1) // skip chart loading state

            val state = awaitItem()
            val chartUiState = state.chartUiState
            assertNotNull(chartUiState)
            assertFalse(chartUiState.isLoading)
            assertEquals("Bitcoin", chartUiState.coinName)
            assertEquals(listOf(45000.0, 47000.0, 50000.0), chartUiState.sparkLine)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Sparkline prices are sorted by timestamp ascending regardless of input order`() = runTest {
        fakeCoinRepository.setPriceHistoryResult(
            Result.Success(
                CoinHistoryResponseDto(
                    data = CoinHistoryData(
                        change = "2.5",
                        history = listOf(
                            CoinPriceDto(price = "50000.0", timestamp = 3000L),
                            CoinPriceDto(price = "45000.0", timestamp = 1000L),
                            CoinPriceDto(price = "47000.0", timestamp = 2000L)
                        )
                    ),
                    status = "success"
                )
            )
        )

        viewModel.uiState.test {
            awaitItem() // wait for coins to load

            viewModel.onCoinLongPressed("fake-coin-id")
            skipItems(1) // skip chart loading state

            val state = awaitItem()
            assertEquals(listOf(45000.0, 47000.0, 50000.0), state.chartUiState?.sparkLine)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Chart is empty and not loading when price history fetch fails`() = runTest {
        fakeCoinRepository.setPriceHistoryResult(Result.Failure(DataError.Remote.SERVER))

        viewModel.uiState.test {
            awaitItem() // wait for coins to load

            viewModel.onCoinLongPressed("fake-coin-id")
            skipItems(1) // skip chart loading state

            val state = awaitItem()
            val chartUiState = state.chartUiState
            assertNotNull(chartUiState)
            assertFalse(chartUiState.isLoading)
            assertTrue(chartUiState.sparkLine.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Chart state is null after onDismissChart`() = runTest {
        viewModel.uiState.test {
            awaitItem() // wait for coins to load

            viewModel.onCoinLongPressed("fake-coin-id")
            skipItems(2) // skip chart loading and chart loaded states

            viewModel.onDismissChart()
            val state = awaitItem()
            assertNull(state.chartUiState)
            cancelAndIgnoreRemainingEvents()
        }
    }

}