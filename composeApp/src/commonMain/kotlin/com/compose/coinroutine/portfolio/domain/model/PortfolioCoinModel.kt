package com.compose.coinroutine.portfolio.domain.model

import com.compose.coinroutine.core.domain.Coin

data class PortfolioCoinModel(
    val coin: Coin,
    val performancePercent: Double,
    val averagePurchasePrice: Double,
    val ownedAmountInUnit: Double,
    val ownedAmountInFiat: Double
)