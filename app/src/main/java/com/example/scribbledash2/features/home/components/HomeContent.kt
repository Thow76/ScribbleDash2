package com.example.scribbledash2.features.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.R
import com.example.scribbledash2.features.home.presentation.HomeUiState

/**
 * Main content of the Home screen displaying title, subtitle and game mode
 */
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onGameModeSelected: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = stringResource(R.string.start_drawing),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )

        Text(
            text = stringResource(R.string.select_game_mode),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics { heading() }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Display all available game modes
        uiState.gameModes.forEach { gameMode ->
            GameModeCard(
                gameMode = gameMode,
                onGameModeSelected = onGameModeSelected
            )
        }
    }
}
