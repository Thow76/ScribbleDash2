package com.example.scribbledash2.features.difficulty.state

/**
 * Events that can be triggered from the DifficultySelection screen
 */
sealed class DifficultySelectionEvent {
    data class DifficultySelected(val difficulty: DifficultyOption) : DifficultySelectionEvent()
    object Retry : DifficultySelectionEvent()
}