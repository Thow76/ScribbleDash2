package com.example.scribbledash2.features.difficulty.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi

/**
 * Row of difficulty option cards that users can select from
 */
@Composable
fun DifficultyOptionsRow(
    difficultyOptions: List<DifficultyOptionUi>,
    onDifficultySelected: (DifficultyOption) -> Unit
) {
    // Calculate the number of difficulty options for semantic collection info
    val optionsCount = difficultyOptions.size

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .semantics {
                // Remove deprecated isContainer
                isTraversalGroup = true
                // Add collection info for accessibility services
                collectionInfo = androidx.compose.ui.semantics.CollectionInfo(
                    rowCount = 1,
                    columnCount = optionsCount
                )
                // Descriptive text for screen readers
                contentDescription = "Difficulty options. Select one of $optionsCount difficulty levels."
            },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (difficultyOptions.isEmpty()) {
            // Display a placeholder when there are no difficulty options
            Text(
                text = "No difficulty options available",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )
        } else {
            difficultyOptions.forEachIndexed { index, difficulty ->
                DifficultyOptionCard(
                    difficultyOption = difficulty.domainOption,
                    onDifficultySelected = { onDifficultySelected(difficulty.domainOption) }
                )
            }
        }
    }
}
