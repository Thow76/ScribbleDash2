package com.example.scribbledash2.navigation

import android.net.Uri
import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult

/**
 * Helper object for building navigation routes.
 */
object NavRoutes {
    object Results {
        fun createRoute(result: ComparisonResult): String {
            val encodedRating = Uri.encode(result.rating)
            return Screen.Results.createRoute(result.score.toString(), encodedRating)
        }
    }

    object Difficulty {
        val route = Screen.DifficultySelection.route
    }
}
