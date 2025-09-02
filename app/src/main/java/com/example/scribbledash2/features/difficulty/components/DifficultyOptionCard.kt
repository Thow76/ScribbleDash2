package com.example.scribbledash2.features.difficulty.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption

/**
 * Card component for displaying a difficulty option
 */
@Composable
fun DifficultyOptionCard(
    difficultyOption: DifficultyOption,
    onDifficultySelected: () -> Unit
) {
    // Define a complete content description for the whole card component
    val displayName = difficultyOption.getDisplayName()
    val cardDescription = "Select ${displayName} difficulty level"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        // Apply padding around the entire component to increase touch target
        modifier = Modifier.padding(8.dp)
    ) {
        Card(
            modifier = Modifier
                .size(108.dp) // Increased from 100dp to improve touch target size
                .clip(RoundedCornerShape(12.dp))
                // Replace clickable with semantics onClick for better accessibility
                .semantics(mergeDescendants = true) {
                    contentDescription = cardDescription
                    role = Role.Button
                    onClick(label = "Select ${displayName}") {
                        onDifficultySelected()
                        true
                    }
                }
                .clickable { onDifficultySelected() },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, Color(0xFF4CAF50)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Box(
                modifier = Modifier.size(108.dp),
                contentAlignment = Alignment.Center
            ) {
                // Difficulty level icon or graphic could be placed here in the future
                // We're clearing inner semantics since the parent has the complete semantics
                Text(
                    text = difficultyOption.multiplier.toString() + "×",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }

        Text(
            text = displayName,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            // Clear individual semantics as the parent Card has complete semantics
            modifier = Modifier
                .padding(top = 8.dp)
                .clearAndSetSemantics { }
        )
    }
}
