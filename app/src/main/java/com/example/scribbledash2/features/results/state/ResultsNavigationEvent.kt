package com.example.scribbledash2.features.results.state

/**
 * Navigation events for the Results screen
 */
sealed class ResultsNavigationEvent {
    object NavigateToDifficultySelection : ResultsNavigationEvent()
}
