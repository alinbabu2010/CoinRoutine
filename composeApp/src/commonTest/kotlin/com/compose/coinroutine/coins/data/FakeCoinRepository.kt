package com.compose.coinroutine.coins.data

import com.compose.coinroutine.coins.data.remote.dto.CoinData
import com.compose.coinroutine.coins.data.remote.dto.CoinDetailsDto
import com.compose.coinroutine.coins.data.remote.dto.CoinDetailsResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryData
import com.compose.coinroutine.coins.data.remote.dto.CoinHistoryResponseDto
import com.compose.coinroutine.coins.data.remote.dto.CoinItemDto
import com.compose.coinroutine.coins.data.remote.dto.CoinPriceDto
import com.compose.coinroutine.coins.data.remote.dto.CoinResponseDto
import com.compose.coinroutine.coins.data.remote.dto.Pagination
import com.compose.coinroutine.coins.domain.repository.CoinRepository
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result

class FakeCoinRepository : CoinRepository {

    private var coinsResult: Result<CoinResponseDto, DataError.Remote> =
        Result.Success(defaultCoinResponse)
    private var coinDetailResult: Result<CoinDetailsResponseDto, DataError.Remote> =
        Result.Success(defaultCoinDetailResponse)
    private var priceHistoryResult: Result<CoinHistoryResponseDto, DataError.Remote> =
        Result.Success(defaultCoinHistoryResponse)

    fun setCoinsResult(result: Result<CoinResponseDto, DataError.Remote>) {
        coinsResult = result
    }

    fun setCoinDetailResult(result: Result<CoinDetailsResponseDto, DataError.Remote>) {
        coinDetailResult = result
    }

    fun setPriceHistoryResult(result: Result<CoinHistoryResponseDto, DataError.Remote>) {
        priceHistoryResult = result
    }

    override suspend fun getListOfCoins(): Result<CoinResponseDto, DataError.Remote> = coinsResult
    override suspend fun getPriceHistory(coinId: String): Result<CoinHistoryResponseDto, DataError.Remote> =
        priceHistoryResult

    override suspend fun getCoinById(coinId: String): Result<CoinDetailsResponseDto, DataError.Remote> =
        coinDetailResult

    companion object {
        val coinItemDto = CoinItemDto(
            uuid = "fake-coin-id",
            symbol = "BTC",
            name = "Bitcoin",
            iconUrl = "https://example.com/bitcoin.png",
            price = "50000.0",
            rank = 1,
            change = "2.5"
        )

        val defaultCoinResponse = CoinResponseDto(
            data = CoinData(coins = listOf(coinItemDto)),
            pagination = Pagination(
                hasNextPage = false,
                hasPreviousPage = false,
                limit = 50,
                nextCursor = null,
                previousCursor = null
            ),
            status = "success"
        )

        val defaultCoinDetailResponse = CoinDetailsResponseDto(
            data = CoinDetailsDto(coin = coinItemDto)
        )

        val defaultCoinHistoryResponse = CoinHistoryResponseDto(
            data = CoinHistoryData(
                change = "2.5",
                history = listOf(
                    CoinPriceDto(price = "45000.0", timestamp = 1000L),
                    CoinPriceDto(price = "47000.0", timestamp = 2000L),
                    CoinPriceDto(price = "50000.0", timestamp = 3000L)
                )
            ),
            status = "success"
        )
    }
}