package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Bitmap

/**
 * Represents the outcome of comparing a user's drawing against the target.
 *
 * @property score similarity score from 0 (no match) to 100 (perfect match)
 * @property rating textual description reflecting how well the drawing matches
 * @property userBitmap rendered bitmap of the user's drawing
 * @property referenceBitmap rendered bitmap of the reference drawing
 */
data class ComparisonResult(
    val score: Int,
    val rating: String,
    val userBitmap: Bitmap? = null,
    val referenceBitmap: Bitmap? = null,
    val userBitmapPath: String? = null,
    val referenceBitmapPath: String? = null,
)
