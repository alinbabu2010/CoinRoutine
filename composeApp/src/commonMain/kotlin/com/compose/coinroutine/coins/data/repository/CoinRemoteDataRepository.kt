package com.compose.coinroutine.coins.data.repository

import com.compose.coinroutine.coins.data.remote.dto.CoinDetailsResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinResponseDto
import com.compose.coinroutine.coins.domain.repository.CoinRepository
import com.compose.coinroutine.core.data.network.safeApiCall
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class CoinRemoteDataRepository(
    private val httpClient: HttpClient
) : CoinRepository {

    override suspend fun getListOfCoins(): Result<CoinResponseDto, DataError.Remote> {
        return safeApiCall { httpClient.get("coins") }
    }

    override suspend fun getPriceHistory(coinId: String): Result<CoinHistoryResponseDto, DataError.Remote> {
        return safeApiCall { httpClient.get("coin/$coinId/price-history") }
    }

    override suspend fun getCoinById(coinId: String): Result<CoinDetailsResponseDto, DataError.Remote> {
        return safeApiCall { httpClient.get("coin/$coinId") }
    }

}