package com.example.scribbledash2.features.difficulty.state

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption

/**
 * Events that can be triggered from the DifficultySelection screen
 */
sealed class DifficultySelectionEvent {
    data class DifficultySelected(val difficulty: DifficultyOption) : DifficultySelectionEvent()
    object Retry : DifficultySelectionEvent()
}