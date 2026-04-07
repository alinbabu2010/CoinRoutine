package com.compose.coinroutine.trade.presentation.buy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.compose.coinroutine.trade.presentation.common.TradeScreen
import com.compose.coinroutine.trade.presentation.common.TradeType
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun BuyScreen(
    coinId: String,
    navigateToPortfolio: () -> Unit
) {

    val viewModel = koinViewModel<BuyViewModel>(
        parameters = {
            parametersOf(coinId)
        }
    )

    val state by viewModel.state.collectAsStateWithLifecycle()

    //TODO: Handle coinId and navigateToPortfolio

    TradeScreen(
        state = state,
        tradType = TradeType.BUY,
        onAmountChange = viewModel::onAmountChange,
        onSubmitClicked = viewModel::onBuyClicked
    )

}