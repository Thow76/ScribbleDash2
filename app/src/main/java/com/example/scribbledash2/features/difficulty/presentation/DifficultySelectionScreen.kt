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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scribbledash2.R
import com.example.scribbledash2.features.difficulty.components.DifficultyContent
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
    viewModel: DifficultySelectionViewModel = viewModel()
) {
    // Collect the UI state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    IconButton(
                        onClick = onCloseClicked,
                        modifier = Modifier.semantics { testTag = "close_button" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close)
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
                onDifficultySelected = { difficulty ->
                    viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(difficulty))
                    onDifficultySelected(difficulty.id)
                }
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
