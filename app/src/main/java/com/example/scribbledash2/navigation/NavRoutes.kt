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
            var route = Screen.Results.createRoute(result.score.toString(), encodedRating)
            val params = mutableListOf<String>()
            result.userBitmapPath?.let {
                params.add("${Screen.Results.USER_BITMAP_PATH}=${Uri.encode(it)}")
            }
            result.referenceBitmapPath?.let {
                params.add("${Screen.Results.REFERENCE_BITMAP_PATH}=${Uri.encode(it)}")
            }
            if (params.isNotEmpty()) {
                route += "?" + params.joinToString("&")
            }
            return route
        }
    }

    object Difficulty {
        val route = Screen.DifficultySelection.route
    }
}
