package com.example.scribbledash2.features.statistics.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.text.DecimalFormat

/**
 * Display a statistic metric with a number, percentage and label.
 */
@Composable
fun StatisticMetric(
    number: Int,
    percentage: Float,
    icon: ImageVector,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier
) {
    val formattedPercentage = DecimalFormat("#.####").format(percentage)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "$formattedPercentage%",
            style = MaterialTheme.typography.bodySmall
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(id = labelRes)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = stringResource(id = labelRes))
        }
    }
}

