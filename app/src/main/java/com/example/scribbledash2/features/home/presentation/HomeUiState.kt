package com.example.scribbledash2.features.home.presentation

/**
 * Represents the UI state of the HomeScreen
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val gameModes: List<GameMode> = listOf(GameMode.OneRoundWonder)
)

/**
 * Represents a game mode in the application
 */
data class GameMode(
    val id: String,
    val name: String,
    val description: String
) {
    companion object {
        val OneRoundWonder = GameMode(
            id = "one_round_wonder",
            name = "One Round Wonder",
            description = "Quick, single round drawing"
        )
    }
}

/**
 * Events that can be triggered from the HomeScreen
 */
sealed interface HomeEvent {
    object GameModeSelected : HomeEvent
    object SecondaryButtonClicked : HomeEvent
}
