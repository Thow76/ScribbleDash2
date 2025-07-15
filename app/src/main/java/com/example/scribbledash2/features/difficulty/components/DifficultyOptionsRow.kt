package com.example.scribbledash2.features.difficulty.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        difficultyOptions.forEach { difficulty ->
            DifficultyOptionCard(
                difficultyOption = difficulty,
                onDifficultySelected = { onDifficultySelected(difficulty) }
            )
        }
    }
}
