package com.compose.coinroutine.trade.domain

import com.compose.coinroutine.core.domain.Coin
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.first

class SellCoinUseCase(
    private val portfolioRepository: PortfolioRepository
) {

    suspend operator fun invoke(
        coin: Coin,
        amountInFiat: Double,
        price: Double
    ): Result<Any, DataError> {
        val sellAllThreshold = 1
        when (val existingCoinResponse = portfolioRepository.getPortfolioCoin(coin.id)) {
            is Result.Success -> {
                val existingCoin = existingCoinResponse.data
                val sellAmountInUnit = amountInFiat / price

                val balance = portfolioRepository.cashBalanceFlow().first()
                if (existingCoin == null || existingCoin.ownedAmountInUnit < sellAmountInUnit) {
                    return Result.Failure(DataError.Local.INSUFFICIENT_FUNDS)
                }

                val remainingAmountInFiat = existingCoin.ownedAmountInFiat - amountInFiat
                val remainingAmountInUnit = existingCoin.ownedAmountInUnit - sellAmountInUnit
                if (remainingAmountInUnit < sellAllThreshold) {
                    portfolioRepository.removeCoinFromPortfolio(coin.id)
                } else {
                    portfolioRepository.savePortfolioCoin(
                        existingCoin.copy(
                            ownedAmountInUnit = remainingAmountInUnit,
                            ownedAmountInFiat = remainingAmountInFiat,
                        )
                    )
                }

                portfolioRepository.updateCashBalance(balance + amountInFiat)
                return Result.Success(Unit)
            }

            is Result.Failure -> {
                return existingCoinResponse
            }
        }
    }
}