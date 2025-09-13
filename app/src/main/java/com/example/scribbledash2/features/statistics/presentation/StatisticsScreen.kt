package com.example.scribbledash2.features.statistics.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Simple screen displaying statistics.
 */
@Composable
fun StatisticsScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = stringResource(id = R.string.statistics))
            StatisticRow(
                statistics = listOf(
                    StatisticData(
                        number = 100,
                        percentage = 60f,
                        icon = Icons.Filled.PlayArrow,
                        labelRes = R.string.games_played
                    )
                )
            )
            StatisticRow(
                statistics = listOf(
                    StatisticData(
                        number = 60,
                        percentage = 60f,
                        icon = Icons.Filled.EmojiEvents,
                        labelRes = R.string.games_won
                    )
                )
            )
            StatisticRow(
                statistics = listOf(
                    StatisticData(
                        number = 40,
                        percentage = 40f,
                        icon = Icons.Filled.Close,
                        labelRes = R.string.games_lost
                    )
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsScreenPreview() {
    val sampleMetrics = listOf(
        StatisticData(
            number = 100,
            percentage = 60f,
            icon = Icons.Filled.PlayArrow,
            labelRes = R.string.games_played
        ),
        StatisticData(
            number = 60,
            percentage = 60f,
            icon = Icons.Filled.EmojiEvents,
            labelRes = R.string.games_won
        ),
        StatisticData(
            number = 40,
            percentage = 40f,
            icon = Icons.Filled.Close,
            labelRes = R.string.games_lost
        )
    )

    ScribbleDash2Theme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = stringResource(id = R.string.statistics))
                sampleMetrics.forEach { stat ->
                    StatisticRow(statistics = listOf(stat))
                }
            }
        }
    }
}
