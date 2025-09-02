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
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scribbledash2.R
import com.example.scribbledash2.features.difficulty.components.DifficultyContent
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.viewmodel.DifficultySelectionViewModel
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Screen for selecting the difficulty level
 *
 * @param onDifficultySelected Callback when a difficulty is selected
 * @param onCloseClicked Callback when the close button is clicked
 * @param viewModel The ViewModel for this screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultySelectionScreen(
    onDifficultySelected: (String) -> Unit,
    onCloseClicked: () -> Unit,
    viewModel: DifficultySelectionViewModel = hiltViewModel()
) {
    // Collect the UI state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // Invisible text for screen readers to announce the screen title
                    Text(
                        text = stringResource(R.string.choose_difficulty),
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
                uiState = uiState,
                onDifficultySelected = { option: DifficultyOption ->
                    viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(option))
                    onDifficultySelected(option.id)
                },
                onRetry = { viewModel.onEvent(DifficultySelectionEvent.Retry) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DifficultySelectionScreenPreview() {
    ScribbleDash2Theme {
        DifficultySelectionScreen(
            onDifficultySelected = {},
            onCloseClicked = {}
        )
    }
}
