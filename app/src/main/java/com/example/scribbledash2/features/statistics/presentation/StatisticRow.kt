package com.example.scribbledash2.features.statistics.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Displays a horizontal row of [StatisticMetric] items with spacing.
 *
 * @param statistics List of statistics to display.
 * @param modifier Optional [Modifier] for this row.
 */
@Composable
fun StatisticRow(
    statistics: List<StatisticData>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        statistics.forEach { stat ->
            StatisticMetric(
                number = stat.number,
                percentage = stat.percentage,
                icon = stat.icon,
                labelRes = stat.labelRes
            )
        }
    }
}

/**
 * Model representing a single statistic metric.
 */
data class StatisticData(
    val number: Int,
    val percentage: Float,
    val icon: ImageVector,
    @StringRes val labelRes: Int
)

