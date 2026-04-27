package com.compose.coinroutine.coins.domain.usecase

import com.compose.coinroutine.coins.data.FakeCoinRepository
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetCoinDetailUseCaseTest {

    private val fakeCoinRepository = FakeCoinRepository()
    private val useCase = GetCoinDetailUseCase(fakeCoinRepository)

    @Test
    fun `Returns mapped coin detail on success`() = runTest {
        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Success)
        val coinModel = result.data
        assertEquals("fake-coin-id", coinModel.coin.id)
        assertEquals("Bitcoin", coinModel.coin.name)
        assertEquals("BTC", coinModel.coin.symbol)
        assertEquals(50000.0, coinModel.price)
        assertEquals(2.5, coinModel.change)
    }

    @Test
    fun `Returns failure on repository error`() = runTest {
        fakeCoinRepository.setCoinDetailResult(Result.Failure(DataError.Remote.NO_INTERNET))

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.NO_INTERNET, result.error)
    }

    @Test
    fun `Returns failure with request timeout error`() = runTest {
        fakeCoinRepository.setCoinDetailResult(Result.Failure(DataError.Remote.REQUEST_TIMEOUT))

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.REQUEST_TIMEOUT, result.error)
    }

    @Test
    fun `Returns failure with server error`() = runTest {
        fakeCoinRepository.setCoinDetailResult(Result.Failure(DataError.Remote.SERVER))

        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.SERVER, result.error)
    }

    @Test
    fun `Mapped coin detail contains correct icon url`() = runTest {
        val result = useCase("fake-coin-id")

        assertTrue(result is Result.Success)
        assertEquals("https://example.com/bitcoin.png", result.data.coin.iconUrl)
    }
}