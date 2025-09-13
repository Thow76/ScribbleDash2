package com.example.scribbledash2.features.statistics.state

/**
 * Represents the UI state for the statistics screen.
 */
data class StatisticsUiState(
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val gamesLost: Int = 0,
)
