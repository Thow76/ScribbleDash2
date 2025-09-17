package com.example.scribbledash2.features.drawscreen.state

import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult

/**
 * Navigation events for the Draw screen
 */
sealed class DrawScreenNavigationEvent {
    data class NavigateToResults(
        val result: ComparisonResult,
        val userBitmapPath: String?,
        val referenceBitmapPath: String?,
    ) : DrawScreenNavigationEvent()
}
