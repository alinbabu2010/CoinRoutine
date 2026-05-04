package com.compose.coinroutine.coins.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CoinsListScreenTest {

    @Test
    fun `shows loading indicator while loading`() = runComposeUiTest {
        setContent {
            CoinsListContent(
                uiState = CoinsUiState(isLoading = true),
                onCoinClick = {},
                onCoinLongPress = {},
                onDismissChart = {}
            )
        }

        onNodeWithTag(CoinsListScreenTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun `shows list and triggers coin click callback`() = runComposeUiTest {
        var clickedCoinId: String? = null
        val coin = CoinUiModel(
            id = "bitcoin",
            name = "Bitcoin",
            symbol = "BTC",
            iconUrl = "https://assets.coingecko.com/coins/images/1/large/bitcoin.png",
            formattedPrice = "$67,000",
            formattedChange = "+2.5%",
            isPositive = true
        )

        setContent {
            CoinsListContent(
                uiState = CoinsUiState(coins = listOf(coin)),
                onCoinClick = { clickedCoinId = it },
                onCoinLongPress = {},
                onDismissChart = {}
            )
        }

        onNodeWithTag(CoinsListScreenTags.LIST).assertIsDisplayed()
        onNodeWithTag("${CoinsListScreenTags.ITEM_PREFIX}${coin.id}").performClick()

        assertEquals("bitcoin", clickedCoinId)
    }

    @Test
    fun `triggers long press callback for coin item`() = runComposeUiTest {
        var longPressedCoinId: String? = null
        val coin = CoinUiModel(
            id = "ethereum",
            name = "Ethereum",
            symbol = "ETH",
            iconUrl = "https://assets.coingecko.com/coins/images/279/large/ethereum.png",
            formattedPrice = "$3,000",
            formattedChange = "-1.2%",
            isPositive = false
        )

        setContent {
            CoinsListContent(
                uiState = CoinsUiState(coins = listOf(coin)),
                onCoinClick = {},
                onCoinLongPress = { longPressedCoinId = it },
                onDismissChart = {}
            )
        }

        onNodeWithTag("${CoinsListScreenTags.ITEM_PREFIX}${coin.id}")
            .performTouchInput { longClick() }

        assertEquals("ethereum", longPressedCoinId)
    }
}
