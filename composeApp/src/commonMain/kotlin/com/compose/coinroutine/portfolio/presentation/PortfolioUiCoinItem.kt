package com.compose.coinroutine.portfolio.presentation

data class PortfolioUiCoinItem(
    val id : String,
    val name: String,
    val iconUrl: String,
    val amountInUnitText: String,
    val amountInFiatText: String,
    val performancePercentText: String,
    val isPositive : Boolean
)
