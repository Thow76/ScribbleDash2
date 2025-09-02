package com.example.scribbledash2.features.difficulty.state


/**
 * Events that can be triggered from the DifficultySelection screen
 */
sealed class DifficultySelectionEvent {
    /**
     * Represents a difficulty selection. The payload can be either a [DifficultyOptionUi]
     * or a simple string ID representing the selected difficulty.
     */
    data class DifficultySelected<T>(val difficulty: T) : DifficultySelectionEvent()

    /** Request to reload the available difficulty options */
    object Retry : DifficultySelectionEvent()
}