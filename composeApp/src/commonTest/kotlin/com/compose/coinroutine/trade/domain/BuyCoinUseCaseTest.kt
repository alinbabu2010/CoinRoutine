package com.compose.coinroutine.trade.domain

import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.trade.data.FakeTradePortfolioRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BuyCoinUseCaseTest {

    private lateinit var fakeRepository: FakeTradePortfolioRepository
    private lateinit var useCase: BuyCoinUseCase

    @BeforeTest
    fun setup() {
        fakeRepository = FakeTradePortfolioRepository()
        useCase = BuyCoinUseCase(fakeRepository)
    }

    @Test
    fun `Returns success and saves new coin when buying with sufficient balance`() = runTest {
        fakeRepository.setExistingCoin(null)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 500.0,
            price = 100.0
        )

        assertTrue(result is Result.Success)
        assertEquals(1, fakeRepository.savedCoins.size)
        val savedCoin = fakeRepository.savedCoins.first()
        assertEquals(5.0, savedCoin.ownedAmountInUnit)      // 500 / 100
        assertEquals(500.0, savedCoin.ownedAmountInFiat)
        assertEquals(100.0, savedCoin.averagePurchasePrice)
        assertEquals(9500.0, fakeRepository.updatedBalance) // 10000 - 500
    }

    @Test
    fun `Returns success and accumulates holdings when buying existing coin`() = runTest {
        // existingPortfolioCoin: 10 units, 1000 fiat, avg price 100
        fakeRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 300.0,
            price = 100.0
        )

        assertTrue(result is Result.Success)
        assertEquals(1, fakeRepository.savedCoins.size)
        val savedCoin = fakeRepository.savedCoins.first()
        assertEquals(13.0, savedCoin.ownedAmountInUnit)      // 10 + (300/100)
        assertEquals(1300.0, savedCoin.ownedAmountInFiat)    // 1000 + 300
        assertEquals(100.0, savedCoin.averagePurchasePrice)  // 1300 / 13
        assertEquals(9700.0, fakeRepository.updatedBalance)  // 10000 - 300
    }

    @Test
    fun `Returns insufficient funds failure when balance is less than purchase amount`() = runTest {
        fakeRepository.setCashBalance(100.0)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 500.0,
            price = 100.0
        )

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Local.INSUFFICIENT_FUNDS, result.error)
        assertTrue(fakeRepository.savedCoins.isEmpty())
    }

    @Test
    fun `Returns failure when repository error occurs while fetching existing coin`() = runTest {
        fakeRepository.setGetPortfolioCoinError(DataError.Remote.SERVER)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 500.0,
            price = 100.0
        )

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.SERVER, result.error)
        assertTrue(fakeRepository.savedCoins.isEmpty())
    }

    @Test
    fun `Returns success when balance exactly equals purchase amount`() = runTest {
        fakeRepository.setExistingCoin(null)
        fakeRepository.setCashBalance(500.0)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 500.0,
            price = 100.0
        )

        assertTrue(result is Result.Success)
        assertEquals(1, fakeRepository.savedCoins.size)
        assertEquals(0.0, fakeRepository.updatedBalance)
    }

    @Test
    fun `Saved coin has correct unit amount calculated from fiat and price`() = runTest {
        fakeRepository.setExistingCoin(null)

        useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 750.0,
            price = 250.0
        )

        val savedCoin = fakeRepository.savedCoins.first()
        assertEquals(3.0, savedCoin.ownedAmountInUnit) // 750 / 250
        assertEquals(750.0, savedCoin.ownedAmountInFiat)
        assertEquals(250.0, savedCoin.averagePurchasePrice)
    }
}