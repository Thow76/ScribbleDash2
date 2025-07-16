package com.example.scribbledash2.features.difficulty.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import com.example.scribbledash2.R
import com.example.scribbledash2.features.difficulty.components.DifficultyContent
import com.example.scribbledash2.features.difficulty.state.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import kotlinx.coroutines.flow.StateFlow

/**
 * Version of DifficultySelectionScreen that can be used in tests without requiring a real ViewModel.
 * This lets us provide fake state and callbacks directly for testing.
 *
 * @param uiState The UI state to display
 * @param onDifficultySelected Callback when a difficulty is selected
 * @param onCloseClicked Callback when the close button is clicked
 * @param onEvent Callback when an event is triggered
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultySelectionScreenWithFakes(
    uiState: StateFlow<DifficultyUiState>,
    onDifficultySelected: (String) -> Unit,
    onCloseClicked: () -> Unit,
    onEvent: (DifficultySelectionEvent) -> Unit
) {
    // Collect the UI state from the provided flow
    val state by uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // Invisible text for screen readers to announce the screen title
                    Text(
                        text = "Choose Difficulty", // Hard-coded for test
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics {
                            contentDescription = "Difficulty Selection Screen"
                        }
                    )
                },
                actions = {
                    IconButton(
                        onClick = onCloseClicked,
                        modifier = Modifier
                            .semantics {
                                testTag = "close_button"
                                contentDescription = "Close difficulty selection and return to home screen"
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null // Content description is on the parent IconButton
                        )
                    }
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
            DifficultyContent(
                uiState = state,
                onDifficultySelected = { difficulty ->
                    onEvent(DifficultySelectionEvent.DifficultySelected(difficulty))
                    onDifficultySelected(difficulty.id)
                },
                onRetry = {
                    onEvent(DifficultySelectionEvent.Retry)
                }
            )
        }
    }
}
