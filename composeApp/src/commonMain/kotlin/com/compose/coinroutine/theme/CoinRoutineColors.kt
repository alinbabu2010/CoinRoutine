package com.compose.coinroutine.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CoinRoutineColorPalette(
    val profitGreen: Color = Color.Unspecified,
    val lostRed: Color = Color.Unspecified
)

internal val ProfitGreenLight = Color(0xFF4CAF50)
internal val LostRedLight = Color(0xFFF44336)

internal val ProfitGreenDark = Color(0xFF81C784)
internal val LostRedDark = Color(0xFFE57373)

val LightCoinRoutineColorPalette = CoinRoutineColorPalette(
    profitGreen = ProfitGreenLight,
    lostRed = LostRedLight
)

val DarkCoinRoutineColorPalette = CoinRoutineColorPalette(
    profitGreen = ProfitGreenDark,
    lostRed = LostRedDark
)

val LocalCoinRoutineColorPalette = compositionLocalOf {
    CoinRoutineColorPalette()
}