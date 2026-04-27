package com.compose.coinroutine.trade.data

import com.compose.coinroutine.core.domain.Coin
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.portfolio.domain.model.PortfolioCoinModel
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeTradePortfolioRepository : PortfolioRepository {

    private val _cashBalance = MutableStateFlow(INITIAL_CASH_BALANCE)
    private var portfolioCoinResult: Result<PortfolioCoinModel?, DataError.Remote> =
        Result.Success(null)

    val savedCoins = mutableListOf<PortfolioCoinModel>()
    val removedCoinIds = mutableListOf<String>()
    var updatedBalance: Double? = null

    fun setExistingCoin(coin: PortfolioCoinModel?) {
        portfolioCoinResult = Result.Success(coin)
    }

    fun setGetPortfolioCoinError(error: DataError.Remote) {
        portfolioCoinResult = Result.Failure(error)
    }

    fun setCashBalance(balance: Double) {
        _cashBalance.value = balance
    }

    override suspend fun initializeBalance() = Unit

    override fun getAllPortfolioCoinsFlow(): Flow<Result<List<PortfolioCoinModel>, DataError.Remote>> =
        MutableStateFlow(Result.Success(emptyList<PortfolioCoinModel>())).asStateFlow()

    override suspend fun getPortfolioCoin(coinId: String): Result<PortfolioCoinModel?, DataError.Remote> =
        portfolioCoinResult

    override suspend fun savePortfolioCoin(portfolioCoin: PortfolioCoinModel): Result<Any, DataError.Local> {
        savedCoins.add(portfolioCoin)
        return Result.Success(Unit)
    }

    override suspend fun removeCoinFromPortfolio(coinId: String) {
        removedCoinIds.add(coinId)
    }

    override fun calculateTotalPortfolioValue(): Flow<Result<Double, DataError.Remote>> =
        MutableStateFlow(Result.Success(0.0)).asStateFlow()

    override fun totalBalanceFlow(): Flow<Result<Double, DataError.Remote>> =
        _cashBalance.map { Result.Success(it) }

    override fun cashBalanceFlow(): Flow<Double> = _cashBalance.asStateFlow()

    override suspend fun updateCashBalance(newBalance: Double) {
        updatedBalance = newBalance
        _cashBalance.value = newBalance
    }

    companion object {
        const val INITIAL_CASH_BALANCE = 10000.0

        val coin = Coin(
            id = "fake-coin-id",
            symbol = "BTC",
            name = "Bitcoin",
            iconUrl = "https://example.com/bitcoin.png"
        )

        val existingPortfolioCoin = PortfolioCoinModel(
            coin = coin,
            ownedAmountInUnit = 10.0,
            ownedAmountInFiat = 1000.0,
            performancePercent = 5.0,
            averagePurchasePrice = 100.0
        )
    }
}