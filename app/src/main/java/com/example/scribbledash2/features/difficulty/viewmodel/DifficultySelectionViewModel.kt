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
        // Load difficulty options when the ViewModel is created
        loadDifficultyOptions()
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
            is DifficultySelectionEvent.Retry -> {
                // When retry is requested, reload difficulty options
                loadDifficultyOptions()
            }
        }
    }

    /**
     * Loads the difficulty options and updates the UI state
     * In a real app, this might fetch data from a repository or network source
     */
    private fun loadDifficultyOptions() {
        try {
            // Set loading state first
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null  // Clear any previous errors
            )

            // Simulate potential loading time for demo purposes
            // In a real app, this would be an async operation with repositories

            // Load options (in a real app, this could fail and throw an exception)
            val options = listOf(
                DifficultyOption.BEGINNER,
                DifficultyOption.CHALLENGING,
                DifficultyOption.MASTER
            )

            // Update UI state with loaded options
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                difficultyOptions = options
            )

        } catch (e: Exception) {
            // Handle errors by updating UI state with error message
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = e.message ?: "Failed to load difficulty options"
            )
        }
    }
}