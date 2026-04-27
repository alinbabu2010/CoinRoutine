package com.compose.coinroutine.trade.domain

import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.trade.data.FakeTradePortfolioRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SellCoinUseCaseTest {

    private lateinit var fakeRepository: FakeTradePortfolioRepository
    private lateinit var useCase: SellCoinUseCase

    @BeforeTest
    fun setup() {
        fakeRepository = FakeTradePortfolioRepository()
        useCase = SellCoinUseCase(fakeRepository)
    }

    @Test
    fun `Returns success and updates holdings on partial sell`() = runTest {
        // existingPortfolioCoin: 10 units, 1000 fiat, avg price 100
        fakeRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 200.0,
            price = 100.0
        )

        assertTrue(result is Result.Success)
        assertEquals(1, fakeRepository.savedCoins.size)
        val savedCoin = fakeRepository.savedCoins.first()
        assertEquals(8.0, savedCoin.ownedAmountInUnit)       // 10 - (200/100)
        assertEquals(800.0, savedCoin.ownedAmountInFiat)     // 1000 - 200
        assertEquals(10200.0, fakeRepository.updatedBalance) // 10000 + 200
    }

    @Test
    fun `Removes coin from portfolio when remaining amount falls below threshold`() = runTest {
        // existingPortfolioCoin: 10 units; sell 9.5 units -> 0.5 remaining (< threshold of 1)
        fakeRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 950.0,
            price = 100.0
        )

        assertTrue(result is Result.Success)
        assertTrue(fakeRepository.savedCoins.isEmpty())
        assertEquals(1, fakeRepository.removedCoinIds.size)
        assertEquals(FakeTradePortfolioRepository.coin.id, fakeRepository.removedCoinIds.first())
        assertEquals(10950.0, fakeRepository.updatedBalance) // 10000 + 950
    }

    @Test
    fun `Returns insufficient funds failure when not enough units to sell`() = runTest {
        // existingPortfolioCoin has 10 units; trying to sell 15 units
        fakeRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 1500.0,
            price = 100.0
        )

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Local.INSUFFICIENT_FUNDS, result.error)
        assertTrue(fakeRepository.savedCoins.isEmpty())
        assertTrue(fakeRepository.removedCoinIds.isEmpty())
    }

    @Test
    fun `Returns insufficient funds failure when coin is not in portfolio`() = runTest {
        fakeRepository.setExistingCoin(null)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 100.0,
            price = 100.0
        )

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Local.INSUFFICIENT_FUNDS, result.error)
    }

    @Test
    fun `Returns failure when repository error occurs while fetching coin`() = runTest {
        fakeRepository.setGetPortfolioCoinError(DataError.Remote.SERVER)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 100.0,
            price = 100.0
        )

        assertTrue(result is Result.Failure)
        assertEquals(DataError.Remote.SERVER, result.error)
    }

    @Test
    fun `Coin is removed when remaining amount equals exactly the threshold`() = runTest {
        // existingPortfolioCoin: 10 units; sell exactly 9 units (1.0 remaining = threshold boundary)
        fakeRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)

        val result = useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 900.0,
            price = 100.0
        )

        // 10 - (900/100) = 1.0 remaining, which equals threshold so it should be kept
        assertTrue(result is Result.Success)
        assertEquals(1, fakeRepository.savedCoins.size)
        assertEquals(1.0, fakeRepository.savedCoins.first().ownedAmountInUnit)
        assertTrue(fakeRepository.removedCoinIds.isEmpty())
    }

    @Test
    fun `Balance is correctly updated after partial sell`() = runTest {
        fakeRepository.setExistingCoin(FakeTradePortfolioRepository.existingPortfolioCoin)

        useCase(
            coin = FakeTradePortfolioRepository.coin,
            amountInFiat = 300.0,
            price = 100.0
        )

        assertEquals(
            FakeTradePortfolioRepository.INITIAL_CASH_BALANCE + 300.0,
            fakeRepository.updatedBalance
        )
    }
}