package com.compose.coinroutine.core.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CoinRoutineColorPalette(
    val profitGreen: Color = Color.Unspecified,
    val lossRed: Color = Color.Unspecified
)

internal val ProfitGreenLight = Color(0xFF4CAF50)
internal val LossRedLight = Color(0xFFF44336)

internal val ProfitGreenDark = Color(0xFF81C784)
internal val LossRedDark = Color(0xFFE57373)

val LightCoinRoutineColorPalette = CoinRoutineColorPalette(
    profitGreen = ProfitGreenLight,
    lossRed = LossRedLight
)

val DarkCoinRoutineColorPalette = CoinRoutineColorPalette(
    profitGreen = ProfitGreenDark,
    lossRed = LossRedDark
)

val LocalCoinRoutineColorPalette = compositionLocalOf {
    CoinRoutineColorPalette()
}