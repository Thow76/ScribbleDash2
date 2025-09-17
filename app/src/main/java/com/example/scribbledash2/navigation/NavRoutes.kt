package com.example.scribbledash2.navigation

import android.net.Uri

/**
 * Helper object for building navigation routes.
 */
object NavRoutes {
    object Results {
        fun createRoute(
            score: Int,
            rating: String,
            userBitmapPath: String? = null,
            referenceBitmapPath: String? = null,
        ): String {
            val encodedRating = Uri.encode(rating)
            var route = Screen.Results.createRoute(score.toString(), encodedRating)
            val params = mutableListOf<String>()
            userBitmapPath?.let { params.add("${Screen.Results.USER_BITMAP_PATH}=${Uri.encode(it)}") }
            referenceBitmapPath?.let {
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
