package com.compose.coinroutine.coins.domain.usecase

import com.compose.coinroutine.coins.data.FakeCoinRepository
import com.compose.coinroutine.coins.data.remote.dto.CoinData
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetCoinsListUseCaseTest {

    private val fakeCoinRepository = FakeCoinRepository()
    private val useCase = GetCoinsListUseCase(fakeCoinRepository)

    @Test
    fun `Returns mapped list of coins on success`() = runTest {
        val result = useCase()

        assertTrue(result is Result.Success)
        val coins = result.data
        assertEquals(1, coins.size)
        val coin = coins.first()
        assertEquals("fake-coin-id", coin.coin.id)
        assertEquals("Bitcoin", coin.coin.name)
        assertEquals("BTC", coin.coin.symbol)
        assertEquals(50000.0, coin.price)
        assertEquals(2.5, coin.change)
    }

    @Test
    fun `Returns failure on repository error`() = runTest {
        fakeCoinRepository.setCoinsResult(Result.Failure(DataError.Remote.SERVER))

        val result = useCase()

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.SERVER, result.error)
    }

    @Test
    fun `Returns empty list when no coins available`() = runTest {
        fakeCoinRepository.setCoinsResult(
            Result.Success(
                FakeCoinRepository.defaultCoinResponse.copy(
                    data = CoinData(coins = emptyList())
                )
            )
        )

        val result = useCase()

        assertTrue(result is Result.Success)
        assertTrue(result.data.isEmpty())
    }

    @Test
    fun `Returns failure with no internet error`() = runTest {
        fakeCoinRepository.setCoinsResult(Result.Failure(DataError.Remote.NO_INTERNET))

        val result = useCase()

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.NO_INTERNET, result.error)
    }

    @Test
    fun `Mapped coin contains correct icon url`() = runTest {
        val result = useCase()

        assertTrue(result is Result.Success)
        assertEquals("https://example.com/bitcoin.png", result.data.first().coin.iconUrl)
    }
}