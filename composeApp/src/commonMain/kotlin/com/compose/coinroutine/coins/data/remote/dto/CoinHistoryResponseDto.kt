package com.compose.coinroutine.coins.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CoinHistoryResponseDto(
    val coinHistoryData: CoinHistoryData,
    val status: String
)

@Serializable
data class CoinHistoryData(
    val change: String,
    val history: List<CoinPriceDto>
)

@Serializable
data class CoinPriceDto(
    val price: String,
    val timestamp: Long
)