package com.example.scribbledash2.features.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.R
import com.example.scribbledash2.features.home.presentation.GameMode

/**
 * Card component for displaying a game mode with a thick green border
 */
@Composable
fun GameModeCard(
    gameMode: GameMode,
    onGameModeSelected: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(
                onClickLabel = stringResource(R.string.game_mode_one_round_wonder_name),
                role = Role.Button
            ) { onGameModeSelected() },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(3.dp, Color(0xFF4CAF50)), // Thick green border as specified in README
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.game_mode_one_round_wonder_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.game_mode_one_round_wonder_description),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Placeholder for game mode image - should be replaced with actual images
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .semantics { contentDescription = "${gameMode.name} image" }
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🎨")
            }
        }
    }
}
