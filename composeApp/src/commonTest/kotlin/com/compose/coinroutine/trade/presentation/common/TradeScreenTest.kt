package com.compose.coinroutine.trade.presentation.common

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import coinroutine.composeapp.generated.resources.Res
import coinroutine.composeapp.generated.resources.error_unknown
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TradeScreenTest {

    @Test
    fun `Check submit button label changed with trade type`() = runComposeUiTest {
        val state = TradeState(
            coin = UiTradeCoinItem(
                id = "bitcoin",
                name = "Bitcoin",
                symbol = "BTC",
                iconUrl = "https://assets.coingecko.com/",
                price = 50000.0
            )
        )
        setContent {
            TradeScreen(
                state = state,
                tradeType = TradeType.BUY,
                onAmountChange = {},
                onSubmitClicked = {}
            )
        }

        onNodeWithText("Buy Now").assertExists()
        onNodeWithText("Buy Now").assertIsDisplayed()
        onNodeWithText("Sell Now").assertDoesNotExist()



        setContent {
            TradeScreen(
                state = state,
                tradeType = TradeType.SELL,
                onAmountChange = {},
                onSubmitClicked = {}
            )
        }

        onNodeWithText("Sell Now").assertExists()
        onNodeWithText("Sell Now").assertIsDisplayed()
        onNodeWithText("Buy Now").assertDoesNotExist()
    }

    @Test
    fun `Check if coin name show properly in buy screen`() = runComposeUiTest {
        val state = TradeState(
            coin = UiTradeCoinItem(
                id = "bitcoin",
                name = "Bitcoin",
                symbol = "BTC",
                iconUrl = "https://assets.coingecko.com/",
                price = 50000.0
            )
        )
        setContent {
            TradeScreen(
                state = state,
                tradeType = TradeType.BUY,
                onAmountChange = {},
                onSubmitClicked = {}
            )
        }

        onNodeWithTag(TradeScreenTags.COIN_NAME).assertExists()
        onNodeWithTag(TradeScreenTags.COIN_NAME).assertIsDisplayed()
        onNodeWithTag(TradeScreenTags.COIN_NAME).assertTextEquals("Bitcoin")
    }

    @Test
    fun `Check error is shown properly`() = runComposeUiTest {
        val state = TradeState(
            coin = UiTradeCoinItem(
                id = "bitcoin",
                name = "Bitcoin",
                symbol = "BTC",
                iconUrl = "https://assets.coingecko.com/",
                price = 50000.0
            ),
            error = Res.string.error_unknown
        )
        setContent {
            TradeScreen(
                state = state,
                tradeType = TradeType.BUY,
                onAmountChange = {},
                onSubmitClicked = {}
            )
        }

        onNodeWithTag(TradeScreenTags.ERROR).assertExists()
        onNodeWithTag(TradeScreenTags.ERROR).assertIsDisplayed()
    }

}