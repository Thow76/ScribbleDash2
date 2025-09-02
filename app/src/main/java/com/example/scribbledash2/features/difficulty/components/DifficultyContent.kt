package com.example.scribbledash2.features.difficulty.components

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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.R
import com.example.scribbledash2.features.common.components.ErrorMessage
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState

/**
 * Main content of the Difficulty Selection screen displaying title, subtitle and difficulty options
 */
@Composable
fun DifficultyContent(
    uiState: DifficultyUiState,
    onDifficultySelected: (DifficultyOption) -> Unit,
    onRetry: (() -> Unit)? = null
) {
    // Add screen reader description for the entire screen
    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Difficulty selection screen. Choose between Beginner, Challenging, or Master difficulty."
                isTraversalGroup = true
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = stringResource(R.string.start_drawing),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics {
                heading()
                contentDescription = "Start drawing heading"
            }
        )

        Text(
            text = stringResource(R.string.choose_difficulty),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics {
                    heading()
                    contentDescription = "Choose a difficulty setting subheading"
                }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Display error message if there's an error
        if (uiState.error != null) {
            ErrorMessage(
                message = uiState.error,
                onRetry = onRetry
            )
        } else {
            // Group difficulty options in a semantic container for screen readers
            Column(
                modifier = Modifier.semantics {
                    contentDescription = "Difficulty options"
                    isTraversalGroup = true
                }
            ) {
                // Display difficulty options in a horizontal row
                DifficultyOptionsRow(
                    difficultyOptions = uiState.difficultyOptions,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }
    }
}
