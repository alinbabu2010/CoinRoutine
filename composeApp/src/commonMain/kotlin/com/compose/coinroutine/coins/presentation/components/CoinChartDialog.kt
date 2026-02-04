package com.compose.coinroutine.coins.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coinroutine.composeapp.generated.resources.Res
import coinroutine.composeapp.generated.resources.coin_chart_title
import coinroutine.composeapp.generated.resources.dialog_dismiss_text
import com.compose.coinroutine.coins.presentation.CoinChartUiState
import com.compose.coinroutine.core.presentation.theme.LocalCoinRoutineColorPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun CoinChartDialog(
    onDismissRequest: () -> Unit,
    chartUiState: CoinChartUiState,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier,
        title = {
            Text(
                text = stringResource(Res.string.coin_chart_title, chartUiState.coinName)
            )
        },
        text = {
            if (chartUiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(40.dp))
                }

            } else {
                PerformanceChart(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(16.dp),
                    nodes = chartUiState.sparkLine,
                    profitColor = LocalCoinRoutineColorPalette.current.profitGreen,
                    lossColor = LocalCoinRoutineColorPalette.current.lossRed
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            Button(
                onClick = onDismissRequest
            ) {
                Text(text = stringResource(Res.string.dialog_dismiss_text))
            }
        }
    )
}