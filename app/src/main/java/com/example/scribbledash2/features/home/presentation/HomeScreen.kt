package com.example.scribbledash2.features.home.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scribbledash2.features.home.components.HomeAppBar
import com.example.scribbledash2.features.home.components.HomeBottomBar
import com.example.scribbledash2.features.home.components.HomeContent
import com.example.scribbledash2.features.home.state.HomeEvent
import com.example.scribbledash2.features.home.viewmodel.HomeViewModel
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * HomeScreen composable that serves as the entry point of the application
 *
 * @param onGameModeSelected Callback invoked when a game mode is selected
 * @param onStatisticsClicked Callback invoked when the statistics button is pressed
 * @param viewModel The ViewModel that manages the screen's state
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGameModeSelected: () -> Unit,
    onStatisticsClicked: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()) {
    // Collect the UI state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            HomeAppBar()
        },
        bottomBar = {
            HomeBottomBar(
                onSecondaryButtonClicked = {
                    viewModel.onEvent(HomeEvent.SecondaryButtonClicked)
                    onStatisticsClicked()
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeContent(
                uiState = uiState,
                onGameModeSelected = {
                    viewModel.onEvent(HomeEvent.GameModeSelected)
                    onGameModeSelected()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ScribbleDash2Theme {
        HomeScreen(onGameModeSelected = {}, onStatisticsClicked = {})
    }
}
