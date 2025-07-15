package com.example.scribbledash2.features.difficulty.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isContainer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.features.difficulty.state.DifficultyOption

/**
 * Row of difficulty option cards that users can select from
 */
@Composable
fun DifficultyOptionsRow(
    difficultyOptions: List<DifficultyOption>,
    onDifficultySelected: (DifficultyOption) -> Unit
) {
    // Calculate the number of difficulty options for semantic collection info
    val optionsCount = difficultyOptions.size

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .semantics {
                // Mark as container to improve keyboard/screen reader navigation
                isContainer = true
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
        difficultyOptions.forEachIndexed { index, difficulty ->
            DifficultyOptionCard(
                difficultyOption = difficulty,
                onDifficultySelected = { onDifficultySelected(difficulty) }
            )
        }
    }
}
