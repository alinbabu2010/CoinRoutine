package com.compose.coinroutine.coins.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.compose.coinroutine.core.presentation.theme.CoinRoutineTheme
import com.compose.coinroutine.core.presentation.theme.LocalCoinRoutineColorPalette

@Composable
fun PerformanceChart(
    modifier: Modifier = Modifier,
    nodes: List<Double>,
    profitColor: Color,
    lossColor: Color
) {
    if (nodes.isEmpty()) return
    val maxValue = nodes.maxOrNull() ?: return
    val minValue = nodes.minOrNull() ?: return
    val lineColor = if (nodes.first() <= nodes.last()) profitColor else lossColor

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val widthPerNode = size.width / (nodes.size - 1)
        val heightRange = maxValue - minValue
        val heightScale = size.height / heightRange

        val points = nodes.mapIndexed { index, value ->
            val x = index * widthPerNode
            val y = size.height - ((value - minValue) * heightScale).toFloat()
            Pair(x, y)
        }

        val path = Path().apply {
            moveTo(points.first().first, points.first().second)
            for (i in 1 until points.size) {
                lineTo(points[i].first, points[i].second)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx())
        )

    }

}

@Preview
@Composable
fun PerformanceChartPreview() {
    CoinRoutineTheme {
        PerformanceChart(
            nodes = listOf(6.0, 12.0, 8.0, 15.0, 14.0, 18.0, 16.0),
            profitColor = LocalCoinRoutineColorPalette.current.profitGreen,
            lossColor = LocalCoinRoutineColorPalette.current.lossRed
        )
    }
}