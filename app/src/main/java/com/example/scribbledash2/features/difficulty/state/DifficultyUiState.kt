package com.example.scribbledash2.features.difficulty.state

/**
 * Represents the UI state for the Difficulty Selection screen
 */
data class DifficultyUiState(
    val isLoading: Boolean = false,
    val difficultyOptions: List<DifficultyOption> = emptyList()
)

/**
 * Represents a difficulty option that users can select
 */
data class DifficultyOption(
    val id: String,
    val name: String,
    val multiplier: Int // For path comparison algorithm
) {
    companion object {
        val BEGINNER = DifficultyOption(
            id = "beginner",
            name = "Beginner",
            multiplier = 15
        )

        val CHALLENGING = DifficultyOption(
            id = "challenging",
            name = "Challenging",
            multiplier = 7
        )

        val MASTER = DifficultyOption(
            id = "master",
            name = "Master",
            multiplier = 4
        )
    }
}

/**
 * Events that can be triggered from the DifficultySelection screen
 */
sealed class DifficultySelectionEvent {
    data class DifficultySelected(val difficulty: DifficultyOption) : DifficultySelectionEvent()
}
