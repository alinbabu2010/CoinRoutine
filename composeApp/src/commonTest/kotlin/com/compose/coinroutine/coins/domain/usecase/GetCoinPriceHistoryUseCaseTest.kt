package com.compose.coinroutine.coins.domain.usecase

import com.compose.coinroutine.coins.data.FakeCoinRepository
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryData
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinPriceDto
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetCoinPriceHistoryUseCaseTest {

    private val fakeCoinRepository = FakeCoinRepository()
    private val useCase = GetCoinPriceHistoryUseCase(fakeCoinRepository)

    @Test
    fun `Returns mapped price history on success`() = runTest {
        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Success)
        val history = result.data
        assertEquals(3, history.size)
        assertEquals(45000.0, history[0].price)
        assertEquals(1000L, history[0].timestamp)
        assertEquals(47000.0, history[1].price)
        assertEquals(2000L, history[1].timestamp)
        assertEquals(50000.0, history[2].price)
        assertEquals(3000L, history[2].timestamp)
    }

    @Test
    fun `Returns failure on repository error`() = runTest {
        fakeCoinRepository.setPriceHistoryResult(Result.Failure(DataError.Remote.REQUEST_TIMEOUT))

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.REQUEST_TIMEOUT, result.error)
    }

    @Test
    fun `Returns empty list when price history is empty`() = runTest {
        fakeCoinRepository.setPriceHistoryResult(
            Result.Success(
                CoinHistoryResponseDto(
                    data = CoinHistoryData(change = "0.0", history = emptyList()),
                    status = "success"
                )
            )
        )

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Success)
        assertTrue(result.data.isEmpty())
    }

    @Test
    fun `Returns failure with server error`() = runTest {
        fakeCoinRepository.setPriceHistoryResult(Result.Failure(DataError.Remote.SERVER))

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.SERVER, result.error)
    }

    @Test
    fun `Maps null price to zero in price history`() = runTest {
        fakeCoinRepository.setPriceHistoryResult(
            Result.Success(
                CoinHistoryResponseDto(
                    data = CoinHistoryData(
                        change = "0.0",
                        history = listOf(CoinPriceDto(price = null, timestamp = 1000L))
                    ),
                    status = "success"
                )
            )
        )

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Success)
        assertEquals(0.0, result.data.first().price)
        assertEquals(1000L, result.data.first().timestamp)
    }
}