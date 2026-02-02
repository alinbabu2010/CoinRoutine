package com.compose.coinroutine

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.compose.coinroutine.coins.presentation.CoinsListScreen
import com.compose.coinroutine.core.presentation.theme.CoinRoutineTheme

@Composable
@Preview
fun App() {
    CoinRoutineTheme {
        CoinsListScreen { }
    }
}