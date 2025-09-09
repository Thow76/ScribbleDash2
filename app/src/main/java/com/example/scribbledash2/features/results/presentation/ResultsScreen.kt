package com.example.scribbledash2.features.results.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Displays the result of a completed drawing round.
 *
 * @param score The calculated accuracy score from 0-100.
 * @param rating A human readable rating describing the score.
 */
@Composable
fun ResultsScreen(
    score: Int,
    rating: String
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Score: $score")
        Text(text = "Rating: $rating")
    }
}

