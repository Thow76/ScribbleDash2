package com.example.scribbledash2.features.difficulty.viewmodel

import androidx.lifecycle.ViewModel
import com.example.scribbledash2.features.difficulty.state.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Difficulty Selection screen
 */
class DifficultySelectionViewModel : ViewModel() {

    // Private mutable state flow
    private val _uiState = MutableStateFlow(DifficultyUiState())

    // Public immutable state flow exposed to the UI
    val uiState: StateFlow<DifficultyUiState> = _uiState.asStateFlow()

    init {
        // Initialize with the three difficulty options
        _uiState.value = DifficultyUiState(
            difficultyOptions = listOf(
                DifficultyOption.Companion.BEGINNER,
                DifficultyOption.Companion.CHALLENGING,
                DifficultyOption.Companion.MASTER
            )
        )
    }

    /**
     * Handles UI events from the DifficultySelectionScreen
     */
    fun onEvent(event: DifficultySelectionEvent) {
        when (event) {
            is DifficultySelectionEvent.DifficultySelected -> {
                // Could handle any state updates needed when difficulty is selected
                // For now, navigation is handled by the UI layer
            }
        }
    }
}