package com.example.scribbledash2.features.results.state

import android.graphics.Bitmap

/**
 * Represents the UI state for the Results screen
 */
data class ResultsUiState(
    val score: Int = 0,
    val rating: String = "",
    val userBitmap: Bitmap? = null,
    val referenceBitmap: Bitmap? = null
)
