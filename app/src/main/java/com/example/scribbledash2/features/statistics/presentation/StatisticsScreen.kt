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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.R
import com.example.scribbledash2.features.statistics.components.StatisticData
import com.example.scribbledash2.features.statistics.components.StatisticRow
import com.example.scribbledash2.features.statistics.viewmodel.StatisticsViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Simple screen displaying statistics.
 */
@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val gamesPlayed = uiState.gamesPlayed
    val gamesWon = uiState.gamesWon
    val gamesLost = uiState.gamesLost

    val winPercentage = if (gamesPlayed == 0) 0f else gamesWon * 100f / gamesPlayed
    val lostPercentage = if (gamesPlayed == 0) 0f else gamesLost * 100f / gamesPlayed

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
                        number = gamesPlayed,
                        percentage = 100f,
                        icon = Icons.Filled.PlayArrow,
                        labelRes = R.string.games_played
                    )
                )
            )
            StatisticRow(
                statistics = listOf(
                    StatisticData(
                        number = gamesWon,
                        percentage = winPercentage,
                        icon = Icons.Filled.EmojiEvents,
                        labelRes = R.string.games_won
                    )
                )
            )
            StatisticRow(
                statistics = listOf(
                    StatisticData(
                        number = gamesLost,
                        percentage = lostPercentage,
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
    ScribbleDash2Theme {
        StatisticsScreen()
    }
}
