package com.compose.coinroutine.coins.data.mapper

import com.compose.coinroutine.coins.data.remote.dto.CoinItemDto
import com.compose.coinroutine.coins.data.remote.dto.CoinPriceDto
import com.compose.coinroutine.coins.domain.model.CoinModel
import com.compose.coinroutine.coins.domain.model.CoinPriceModel
import com.compose.coinroutine.core.domain.Coin

fun CoinItemDto.toCoinModel() = CoinModel(
    coin = Coin(
        id = this.uuid,
        name = this.name,
        symbol = this.symbol,
        iconUrl = this.iconUrl
    ),
    price = this.price.toDouble(),
    change = this.change.toDouble()
)

fun CoinPriceDto.toCoinPriceModel() = CoinPriceModel(
    price = this.price?.toDouble() ?: 0.0,
    timestamp = this.timestamp
)