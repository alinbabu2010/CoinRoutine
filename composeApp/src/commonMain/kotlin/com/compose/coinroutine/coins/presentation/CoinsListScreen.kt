package com.compose.coinroutine.coins.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coinroutine.composeapp.generated.resources.Res
import coinroutine.composeapp.generated.resources.coins_list_title
import com.compose.coinroutine.coins.presentation.components.CoinChartDialog
import com.compose.coinroutine.core.presentation.theme.CoinRoutineTheme
import com.compose.coinroutine.core.presentation.theme.LocalCoinRoutineColorPalette
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CoinsListScreen(
    onCoinClick: (String) -> Unit,
) {
    val coinsListViewModel = koinViewModel<CoinsListViewModel>()
    val uiState by coinsListViewModel.uiState.collectAsStateWithLifecycle()

    CoinsListContent(
        uiState = uiState,
        onCoinClick = onCoinClick,
        onCoinLongPress = { coinId -> coinsListViewModel.onCoinLongPressed(coinId) },
        onDismissChart = { coinsListViewModel.onDismissChart() }
    )
}

@Composable
internal fun CoinsListContent(
    uiState: CoinsUiState,
    onCoinClick: (String) -> Unit,
    onCoinLongPress: (String) -> Unit,
    onDismissChart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 8.dp)
    ) {
        if (uiState.chartUiState != null) {
            CoinChartDialog(
                onDismissRequest = onDismissChart,
                chartUiState = uiState.chartUiState
            )
        }
        CoinsList(
            isLoading = uiState.isLoading,
            coins = uiState.coins,
            onCoinClick = onCoinClick,
            onCoinLongPress = onCoinLongPress
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CoinsList(
    isLoading: Boolean,
    coins: List<CoinUiModel>,
    onCoinClick: (String) -> Unit,
    onCoinLongPress: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag(CoinsListScreenTags.LIST),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = WindowInsets.navigationBars.asPaddingValues()
        ) {
            item {
                Text(
                    text = stringResource(Res.string.coins_list_title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularWavyProgressIndicator(
                            modifier = Modifier
                                .size(60.dp)
                                .testTag(CoinsListScreenTags.LOADING)
                        )
                    }
                }
            }
            items(coins.size) { index ->
                val isLastItem = index == coins.size - 1
                val coin = coins[index]
                CoinListItem(
                    modifier = if (isLastItem) Modifier.padding(bottom = 16.dp) else Modifier,
                    coin = coin,
                    onCoinClick = onCoinClick,
                    onCoinLongPress = onCoinLongPress
                )
            }
        }
    }
}


@Composable
private fun CoinListItem(
    modifier: Modifier,
    coin: CoinUiModel,
    onCoinClick: (String) -> Unit,
    onCoinLongPress: (String) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${CoinsListScreenTags.ITEM_PREFIX}${coin.id}")
            .clip(RoundedCornerShape(4.dp))
            .background(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(4.dp),
            )
            .combinedClickable(
                onLongClick = { onCoinLongPress(coin.id) },
                onClick = { onCoinClick(coin.id) }
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AsyncImage(
            model = coin.iconUrl,
            contentDescription = coin.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.clip(CircleShape).size(60.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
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
                text = coin.symbol,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = coin.formattedPrice,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
            )
            Text(
                text = coin.formattedChange,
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
@Preview
private fun CoinListItemPreview() {
    CoinRoutineTheme {
        CoinListItem(
            modifier = Modifier,
            coin = CoinUiModel(
                id = "bitcoin",
                name = "Bitcoin",
                symbol = "BTC",
                iconUrl = "https://assets.coingecko.com/coins/images/1/large/bitcoin.png",
                formattedPrice = "$67,000",
                formattedChange = "+2.5%",
                isPositive = true
            ),
            onCoinClick = {},
            onCoinLongPress = {}
        )

    }
}

internal object CoinsListScreenTags {
    const val LOADING = "coins_loading"
    const val LIST = "coins_list"
    const val ITEM_PREFIX = "coin_list_item_"
}