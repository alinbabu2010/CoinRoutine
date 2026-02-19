package com.compose.coinroutine.portfolio.data.repository

import androidx.sqlite.SQLiteException
import com.compose.coinroutine.coins.domain.repository.CoinRepository
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.domain.Result.Companion.onFailure
import com.compose.coinroutine.core.domain.Result.Companion.onSuccess
import com.compose.coinroutine.portfolio.data.local.dao.PortfolioDao
import com.compose.coinroutine.portfolio.data.local.dao.UserBalanceDao
import com.compose.coinroutine.portfolio.data.local.entites.UserBalanceEntity
import com.compose.coinroutine.portfolio.data.mappers.toPortfolioCoinEntity
import com.compose.coinroutine.portfolio.data.mappers.toPortfolioCoinModel
import com.compose.coinroutine.portfolio.domain.model.PortfolioCoinModel
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

@OptIn(ExperimentalCoroutinesApi::class)
class PortfolioRepositoryImpl(
    private val portfolioDao: PortfolioDao,
    private val userBalanceDao: UserBalanceDao,
    private val coinRepository: CoinRepository
) : PortfolioRepository {

    override suspend fun initializeBalance() {
        val currentBalance = userBalanceDao.getCashBalance()
        if (currentBalance == null) {
            userBalanceDao.insertBalance(
                UserBalanceEntity(cashBalance = 10000.0)
            )
        }
    }

    override fun getAllPortfolioCoinsFlow(): Flow<Result<List<PortfolioCoinModel>, DataError.Remote>> {
        return portfolioDao.getAllOwnedCoins().flatMapLatest { portfolioCoinEntities ->
            if (portfolioCoinEntities.isEmpty()) {
                flow {
                    emit(Result.Success(emptyList<PortfolioCoinModel>()))
                }
            } else {
                flow {
                    coinRepository.getListOfCoins()
                        .onFailure {
                            emit(Result.Failure(it))
                        }
                        .onSuccess { coinsDto ->
                            val portfolioCoins = portfolioCoinEntities.mapNotNull { entity ->
                                val coin = coinsDto.data.coins.find { it.uuid == entity.coinId }
                                coin?.let {
                                    entity.toPortfolioCoinModel(it.price.toDouble())
                                }
                            }
                            emit(Result.Success(portfolioCoins))

                        }
                }
            }
        }.catch {
            emit(Result.Failure(DataError.Remote.UNKNOWN))
        }
    }

    override suspend fun getPortfolioCoin(coinId: String): Result<PortfolioCoinModel?, DataError.Remote> {
        coinRepository.getCoinById(coinId)
            .onFailure {
                return Result.Failure(it)
            }
            .onSuccess { coinDetailsDto ->
                val portfolioCoinEntity = portfolioDao.getOwnedCoinById(coinId)
                return if (portfolioCoinEntity != null) {
                    val currentPrice = coinDetailsDto.data.coin.price.toDouble()
                    Result.Success(portfolioCoinEntity.toPortfolioCoinModel(currentPrice))
                } else {
                    Result.Success(null)
                }
            }

        return Result.Failure(DataError.Remote.UNKNOWN)
    }

    override suspend fun savePortfolioCoin(portfolioCoin: PortfolioCoinModel): Result<Any, DataError.Local> {
        try {
            portfolioDao.insert(portfolioCoin.toPortfolioCoinEntity())
            return Result.Success(Unit)
        } catch (_: SQLiteException) {
            return Result.Failure(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun removeCoinFromPortfolio(coinId: String) {
        portfolioDao.deletePortfolioItem(coinId)
    }

    override fun calculateTotalPortfolioValue(): Flow<Result<Double, DataError.Remote>> {
        return portfolioDao.getAllOwnedCoins().flatMapLatest { portfolioCoinEntities ->
            if (portfolioCoinEntities.isEmpty()) {
                flow {
                    emit(Result.Success(0.0))
                }
            } else {
                flow {
                    val apiResult = coinRepository.getListOfCoins()
                    apiResult.onFailure {
                        emit(Result.Failure(it))
                    }.onSuccess {
                        val totalValue = portfolioCoinEntities.sumOf { ownedCoin ->
                            val coinPrice = it.data.coins.find { coin ->
                                coin.uuid == ownedCoin.coinId
                            }?.price?.toDouble() ?: 0.0
                            ownedCoin.amountOwned * coinPrice
                        }
                        emit(Result.Success(totalValue))
                    }
                }

            }
        }.catch {
            emit(Result.Failure(DataError.Remote.UNKNOWN))
        }
    }

    override fun totalBalanceFlow(): Flow<Result<Double, DataError.Remote>> {
        return combine(
            cashBalanceFlow(),
            calculateTotalPortfolioValue()
        ) { cashBalanceResult, portfolioValueResult ->
            when (portfolioValueResult) {
                is Result.Success -> Result.Success(cashBalanceResult + portfolioValueResult.data)
                is Result.Failure -> Result.Failure(portfolioValueResult.error)
            }
        }
    }

    override fun cashBalanceFlow(): Flow<Double> {
        return flow {
            emit(userBalanceDao.getCashBalance() ?: 10000.0)
        }
    }

    override suspend fun updateCashBalance(newBalance: Double) {
        userBalanceDao.updateCashBalance(newBalance)
    }

}