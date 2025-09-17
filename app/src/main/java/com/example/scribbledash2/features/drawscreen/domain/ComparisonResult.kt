package com.example.scribbledash2.features.drawscreen.domain

/**
 * Represents the outcome of comparing a user's drawing against the target.
 *
 * @property score similarity score from 0 (no match) to 100 (perfect match)
 * @property rating textual description reflecting how well the drawing matches
 */
data class ComparisonResult(
    val score: Int,
    val rating: String,
    val userBitmapPath: String? = null,
    val referenceBitmapPath: String? = null,
)
