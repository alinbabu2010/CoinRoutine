package com.compose.coinroutine

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.compose.coinroutine.biometric.BiometricScreen
import com.compose.coinroutine.coins.presentation.CoinsListScreen
import com.compose.coinroutine.core.navigation.Biometric
import com.compose.coinroutine.core.navigation.Buy
import com.compose.coinroutine.core.navigation.Coins
import com.compose.coinroutine.core.navigation.Portfolio
import com.compose.coinroutine.core.navigation.Sell
import com.compose.coinroutine.core.presentation.theme.CoinRoutineTheme
import com.compose.coinroutine.portfolio.presentation.PortfolioScreen
import com.compose.coinroutine.trade.presentation.buy.BuyScreen
import com.compose.coinroutine.trade.presentation.sell.SellScreen

@Composable
@Preview
fun App() {

    val navController = rememberNavController()

    CoinRoutineTheme {
        NavHost(
            navController = navController,
            modifier = Modifier.fillMaxSize(),
            startDestination = Biometric
        ) {

            composable<Biometric> {
                BiometricScreen(
                    onSuccess = {
                        navController.navigate(Portfolio) {
                            popUpTo(Biometric) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable<Portfolio> {
                PortfolioScreen(
                    onCoinItemClicked = { coinId ->
                        navController.navigate(Sell(coinId))
                    },
                    onDiscoverCoinsClicked = {
                        navController.navigate(Coins)
                    }
                )
            }

            composable<Coins> {
                CoinsListScreen { coinId ->
                    navController.navigate(Buy(coinId))
                }
            }

            composable<Buy> { navBackStackEntry ->
                val coinId = navBackStackEntry.toRoute<Buy>().coinId
                BuyScreen(
                    coinId = coinId,
                    navigateToPortfolio = {
                        navController.navigate(Portfolio) {
                            popUpTo(Portfolio) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable<Sell> { navBackStackEntry ->
                val coinId = navBackStackEntry.toRoute<Sell>().coinId
                SellScreen(
                    coinId = coinId,
                    navigateToPortfolio = {
                        navController.navigate(Portfolio) {
                            popUpTo(Portfolio) {
                                inclusive = true
                            }
                        }
                    }
                )

            }

        }

    }
}