package com.compose.coinroutine.coins.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CoinResponseDto(
    val coinData: CoinData,
    val pagination: Pagination,
    val status: String
)

@Serializable
data class CoinData(
    val coins: List<CoinItemDto>
)

@Serializable
data class CoinItemDto(
    val uuid: String,
    val symbol: String,
    val name: String,
    val iconUrl: String,
    val price: String,
    val rank: Int,
    val change: String
)

@Serializable
data class Pagination(
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean,
    val limit: Int,
    val nextCursor: String?,
    val previousCursor: String?
)