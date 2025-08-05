package com.example.scribbledash2.features.difficulty.state

/**
 * Represents the UI state for the Difficulty Selection screen
 * Focused purely on UI presentation concerns
 */
data class DifficultyUiState(
    val isLoading: Boolean = false,
    val difficultyOptions: List<DifficultyOptionUi> = emptyList(),
    val error: String? = null // Error message to display, null means no error
)
