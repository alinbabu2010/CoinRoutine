package com.compose.coinroutine.trade.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coinroutine.composeapp.generated.resources.Res
import coinroutine.composeapp.generated.resources.buy_amount
import coinroutine.composeapp.generated.resources.buy_now
import coinroutine.composeapp.generated.resources.sell_amount
import coinroutine.composeapp.generated.resources.sell_now
import com.compose.coinroutine.core.presentation.theme.CoinRoutineTheme
import com.compose.coinroutine.core.presentation.theme.LocalCoinRoutineColorPalette
import com.compose.coinroutine.trade.presentation.common.components.CurrencyVisualTransformation
import org.jetbrains.compose.resources.stringResource

@Composable
fun TradeScreen(
    state: TradeState,
    tradeType: TradeType,
    onAmountChange: (String) -> Unit,
    onSubmitClicked: () -> Unit,
) {

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onBackground,
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                AsyncImage(
                    model = state.coin?.iconUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(4.dp).clip(CircleShape).size(24.dp)
                )
                Text(
                    text = state.coin?.name ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(4.dp).testTag(TradeScreenTags.COIN_NAME)
                )
            }
            Text(
                text = when (tradeType) {
                    TradeType.BUY -> stringResource(Res.string.buy_amount)
                    TradeType.SELL -> stringResource(Res.string.sell_amount)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            CenteredDollarTextField(
                amountText = state.amount,
                onAmountChange = onAmountChange
            )
            Text(
                text = state.availableAmount,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(4.dp)
            )
            if (state.error != null) {
                Text(
                    text = stringResource(state.error),
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalCoinRoutineColorPalette.current.lossRed,
                    modifier = Modifier.padding(8.dp).testTag(TradeScreenTags.ERROR)
                )
            }

        }
        Button(
            onClick = onSubmitClicked,
            colors = ButtonDefaults.buttonColors(
                containerColor = when (tradeType) {
                    TradeType.BUY -> LocalCoinRoutineColorPalette.current.profitGreen
                    TradeType.SELL -> LocalCoinRoutineColorPalette.current.lossRed
                }
            ),
            contentPadding = PaddingValues(horizontal = 64.dp),
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .clip(RoundedCornerShape(32.dp))
        ) {
            Text(
                text = when (tradeType) {
                    TradeType.BUY -> stringResource(Res.string.buy_now)
                    TradeType.SELL -> stringResource(Res.string.sell_now)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = when (tradeType) {
                    TradeType.BUY -> MaterialTheme.colorScheme.onPrimary
                    TradeType.SELL -> MaterialTheme.colorScheme.onBackground
                }
            )
        }
    }

}

@Composable
fun CenteredDollarTextField(
    modifier: Modifier = Modifier,
    amountText: String,
    onAmountChange: (String) -> Unit,

    ) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val currencyVisualTransformation = rememberCurrencyVisualTransformation()

    val displayText = amountText.trimStart('$')
    BasicTextField(
        value = displayText,
        onValueChange = { newValue ->
            val trimmedValue = newValue.trimStart('0').trim { it.isDigit().not() }
            if (trimmedValue.isEmpty() || trimmedValue.toInt() <= 10000) {
                onAmountChange(trimmedValue)
            }
        },
        modifier = modifier
            .focusRequester(focusRequester)
            .padding(16.dp),
        singleLine = true,
        textStyle = TextStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
        decorationBox = { innerTextField ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.height(56.dp).wrapContentWidth()
            ) {
                innerTextField()
            }
        },
        cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
        visualTransformation = currencyVisualTransformation
    )
}


@Composable
fun rememberCurrencyVisualTransformation(): VisualTransformation {
    val inspectionMode = LocalInspectionMode.current
    return remember {
        VisualTransformation.None.takeIf { inspectionMode } ?: CurrencyVisualTransformation()
    }
}

@Preview
@Composable
private fun TradeScreenBuyPreview() {
    CoinRoutineTheme(isDarkTheme = true) {
        TradeScreen(
            state = TradeState(
                coin = UiTradeCoinItem(
                    id = "1",
                    name = "Bitcoin",
                    symbol = "BTC",
                    iconUrl = "https://s2.coinmarketcap.com/static/img/coins/64x64/1.png",
                    price = 30000.0
                ),
                availableAmount = "Available: 1,250.00",
                error = null
            ),
            tradeType = TradeType.BUY,
            onAmountChange = {},
            onSubmitClicked = {}
        )
    }
}

@Preview
@Composable
private fun TradeScreenSellPreview() {
    CoinRoutineTheme(isDarkTheme = false) {
        TradeScreen(
            state = TradeState(
                coin = UiTradeCoinItem(
                    id = "1",
                    name = "Bitcoin",
                    symbol = "BTC",
                    iconUrl = "https://s2.coinmarketcap.com/static/img/coins/64x64/1.png",
                    price = 30000.0
                ),
                availableAmount = "Available: 0.75 BTC",
                error = null
            ),
            tradeType = TradeType.SELL,
            onAmountChange = {},
            onSubmitClicked = {}
        )
    }
}

internal object TradeScreenTags {
    const val COIN_NAME = "trade_screen_coin_name"
    const val ERROR = "trade_screen_error"
}