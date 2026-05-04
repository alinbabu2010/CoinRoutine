package com.compose.coinroutine.portfolio.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PortfolioScreenTest {

    @Test
    fun `shows loading indicator while loading`() = runComposeUiTest {
        setContent {
            PortfolioScreenContent(
                portfolioUiState = PortfolioState(isLoading = true),
                onCoinItemClicked = {},
                onDiscoverCoinsClicked = {}
            )
        }

        onNodeWithTag(PortfolioScreenTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun `shows empty state and triggers discover callback`() = runComposeUiTest {
        var discoverClickCount = 0

        setContent {
            PortfolioScreenContent(
                portfolioUiState = PortfolioState(
                    portfolioValue = "$0.00",
                    cashBalance = "$0.00",
                    showBuyButton = false,
                    coins = emptyList()
                ),
                onCoinItemClicked = {},
                onDiscoverCoinsClicked = { discoverClickCount++ }
            )
        }

        onNodeWithTag(PortfolioScreenTags.EMPTY_SECTION).assertIsDisplayed()
        onNodeWithTag(PortfolioScreenTags.DISCOVER_BUTTON).performClick()

        assertEquals(1, discoverClickCount)
    }

    @Test
    fun `shows coins list and triggers coin click callback`() = runComposeUiTest {
        var clickedCoinId: String? = null
        val coin = PortfolioUiCoinItem(
            id = "bitcoin",
            name = "Bitcoin",
            iconUrl = "https://assets.coingecko.com/coins/images/1/large/bitcoin.png",
            amountInUnitText = "0.1 BTC",
            amountInFiatText = "$6,700",
            performancePercentText = "+2.5%",
            isPositive = true
        )

        setContent {
            PortfolioScreenContent(
                portfolioUiState = PortfolioState(
                    portfolioValue = "$6,700",
                    cashBalance = "$300",
                    showBuyButton = false,
                    coins = listOf(coin)
                ),
                onCoinItemClicked = { clickedCoinId = it },
                onDiscoverCoinsClicked = {}
            )
        }

        onNodeWithTag(PortfolioScreenTags.COINS_LIST).assertIsDisplayed()
        onNodeWithTag("${PortfolioScreenTags.ITEM_PREFIX}${coin.id}").performClick()

        assertEquals("bitcoin", clickedCoinId)
    }

    @Test
    fun `shows buy button and triggers discover callback`() = runComposeUiTest {
        var discoverClickCount = 0

        setContent {
            PortfolioScreenContent(
                portfolioUiState = PortfolioState(
                    portfolioValue = "$0.00",
                    cashBalance = "$0.00",
                    showBuyButton = true,
                    coins = emptyList()
                ),
                onCoinItemClicked = {},
                onDiscoverCoinsClicked = { discoverClickCount++ }
            )
        }

        onNodeWithTag(PortfolioScreenTags.BUY_BUTTON).assertIsDisplayed().performClick()

        assertEquals(1, discoverClickCount)
    }
}
