package com.compose.coinroutine.coins.domain.repository

import com.compose.coinroutine.coins.data.remote.dto.CoinDetailsResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinResponseDto
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result

interface CoinRepository {
    suspend fun getListOfCoins(): Result<CoinResponseDto, DataError.Remote>
    suspend fun getPriceHistory(coinId: String): Result<CoinHistoryResponseDto, DataError.Remote>
    suspend fun getCoinById(coinId: String): Result<CoinDetailsResponseDto, DataError.Remote>
}