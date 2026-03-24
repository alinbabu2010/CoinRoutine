package com.compose.coinroutine.trade.presentation.mapper

import com.compose.coinroutine.core.domain.Coin
import com.compose.coinroutine.trade.presentation.common.UiTradeCoinItem

fun UiTradeCoinItem.toCoin() = Coin(
    id = id,
    name = name,
    symbol = symbol,
    iconUrl = iconUrl
)