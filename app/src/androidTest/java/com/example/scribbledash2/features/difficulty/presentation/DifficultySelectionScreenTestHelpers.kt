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
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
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
                    Text(
                        text = stringResource(R.string.choose_difficulty),
                        modifier = Modifier.semantics {
                            contentDescription = "Difficulty Selection Screen"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onCloseClicked,
                        modifier = Modifier.semantics {
                            contentDescription = "Close difficulty selection and return to home screen"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            DifficultyContent(
                uiState = state,
                onDifficultySelected = { difficultyOptionUi ->
                    // Convert UI model back to domain ID for callback
                    onDifficultySelected(difficultyOptionUi.id)
                },
                onRetry = {
                    // Handle retry by triggering the retry event
                    onEvent(DifficultySelectionEvent.Retry)
                }
            )
        }
    }
}
