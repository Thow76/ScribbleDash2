package com.example.scribbledash2.features.home.state

/**
 * Events that can be triggered from the HomeScreen
 */
sealed interface HomeEvent {
    object GameModeSelected : HomeEvent
    object SecondaryButtonClicked : HomeEvent
}