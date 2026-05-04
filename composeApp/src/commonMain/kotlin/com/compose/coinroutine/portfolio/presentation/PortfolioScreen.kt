package com.compose.coinroutine.portfolio.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coinroutine.composeapp.generated.resources.Res
import coinroutine.composeapp.generated.resources.buy_coin
import coinroutine.composeapp.generated.resources.cash_balance
import coinroutine.composeapp.generated.resources.discover_coins
import coinroutine.composeapp.generated.resources.empty_portfolio
import coinroutine.composeapp.generated.resources.owned_coins
import coinroutine.composeapp.generated.resources.total_value
import com.compose.coinroutine.core.presentation.theme.LocalCoinRoutineColorPalette
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PortfolioScreen(
    onCoinItemClicked: (String) -> Unit,
    onDiscoverCoinsClicked: () -> Unit
) {
    val portfolioViewModel = koinViewModel<PortfolioViewModel>()
    val uiState by portfolioViewModel.uiState.collectAsStateWithLifecycle()

    PortfolioScreenContent(
        portfolioUiState = uiState,
        onCoinItemClicked = onCoinItemClicked,
        onDiscoverCoinsClicked = onDiscoverCoinsClicked
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PortfolioScreenContent(
    portfolioUiState: PortfolioState,
    onCoinItemClicked: (String) -> Unit,
    onDiscoverCoinsClicked: () -> Unit
) {
    if (portfolioUiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.inversePrimary),
            contentAlignment = Alignment.Center
        ) {
            CircularWavyProgressIndicator(
                modifier = Modifier
                    .size(64.dp)
                    .testTag(PortfolioScreenTags.LOADING),
                color = LocalCoinRoutineColorPalette.current.profitGreen
            )
        }
    } else {
        PortfolioContent(
            portfolioUiState = portfolioUiState,
            onCoinItemClicked = onCoinItemClicked,
            onDiscoverCoinsClicked = onDiscoverCoinsClicked
        )
    }

}

@Composable
internal fun PortfolioContent(
    portfolioUiState: PortfolioState,
    onCoinItemClicked: (String) -> Unit,
    onDiscoverCoinsClicked: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.inversePrimary)
    ) {
        PortfolioBalanceSection(
            portfolioValue = portfolioUiState.portfolioValue,
            cashBalance = portfolioUiState.cashBalance,
            showBuyButton = portfolioUiState.showBuyButton,
            onBuyButtonClicked = onDiscoverCoinsClicked
        )
        PortfolioCoinsList(
            coins = portfolioUiState.coins,
            onCoinItemClicked = onCoinItemClicked,
            onDiscoverCoinsClicked = onDiscoverCoinsClicked
        )
    }
}

@Composable
private fun PortfolioBalanceSection(
    portfolioValue: String,
    cashBalance: String,
    showBuyButton: Boolean,
    onBuyButtonClicked: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxHeight(0.3f)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.inversePrimary)
            .padding(32.dp)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(Res.string.total_value),
                color = MaterialTheme.colorScheme.primary,
                fontSize = MaterialTheme.typography.titleSmall.fontSize
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = portfolioValue,
                color = MaterialTheme.colorScheme.primary,
                fontSize = MaterialTheme.typography.headlineLarge.fontSize,
            )
            Text(
                text = stringResource(Res.string.cash_balance, cashBalance),
                color = MaterialTheme.colorScheme.primary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize
            )
            if (showBuyButton) {
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onBuyButtonClicked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalCoinRoutineColorPalette.current.profitGreen,
                    ),
                    contentPadding = PaddingValues(horizontal = 64.dp),
                    modifier = Modifier.testTag(PortfolioScreenTags.BUY_BUTTON)
                ) {
                    Text(
                        text = stringResource(Res.string.buy_coin),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }


    }
}

@Composable
private fun PortfolioCoinsList(
    coins: List<PortfolioUiCoinItem>,
    onCoinItemClicked: (String) -> Unit,
    onDiscoverCoinsClicked: () -> Unit
) {

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (coins.isEmpty()) {
            PortfolioEmptySection(onDiscoverCoinsClicked = onDiscoverCoinsClicked)
            return@Box
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.owned_coins),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PortfolioScreenTags.COINS_LIST),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(coins) { coin ->
                        PortfolioCoinListItem(
                            coin = coin,
                            onClick = { onCoinItemClicked(coin.id) }
                        )
                    }
                }
            }
        }

    }
}

@Composable
private fun PortfolioCoinListItem(
    coin: PortfolioUiCoinItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${PortfolioScreenTags.ITEM_PREFIX}${coin.id}")
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        AsyncImage(
            model = coin.iconUrl,
            contentDescription = coin.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.padding(4.dp).clip(CircleShape).size(40.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = coin.name,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
            )
            Text(
                text = coin.amountInUnitText,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = coin.amountInFiatText,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
            )
            Text(
                text = coin.performancePercentText,
                color = if (coin.isPositive) {
                    LocalCoinRoutineColorPalette.current.profitGreen
                } else {
                    LocalCoinRoutineColorPalette.current.lossRed
                },
                fontSize = MaterialTheme.typography.titleSmall.fontSize,
            )
        }
    }
}

@Composable
private fun PortfolioEmptySection(
    onDiscoverCoinsClicked: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .testTag(PortfolioScreenTags.EMPTY_SECTION)
    ) {
        Text(
            text = stringResource(Res.string.empty_portfolio),
            color = MaterialTheme.colorScheme.primary,
            fontSize = MaterialTheme.typography.titleSmall.fontSize
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onDiscoverCoinsClicked,
            colors = ButtonDefaults.buttonColors(
                containerColor = LocalCoinRoutineColorPalette.current.profitGreen,
            ),
            contentPadding = PaddingValues(horizontal = 64.dp),
            modifier = Modifier.testTag(PortfolioScreenTags.DISCOVER_BUTTON)
        ) {
            Text(
                text = stringResource(Res.string.discover_coins),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

internal object PortfolioScreenTags {
    const val LOADING = "portfolio_loading"
    const val BUY_BUTTON = "portfolio_buy_button"
    const val COINS_LIST = "portfolio_coins_list"
    const val EMPTY_SECTION = "portfolio_empty_section"
    const val DISCOVER_BUTTON = "portfolio_discover_button"
    const val ITEM_PREFIX = "portfolio_coin_item_"
}
