package com.compose.coinroutine.coins.domain.model

import com.compose.coinroutine.core.domain.Coin

data class CoinModel(
    val coin: Coin,
    val price: String,
    val change: String
)
