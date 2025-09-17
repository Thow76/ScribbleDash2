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
            val baseRoute = Screen.Results.createRoute(
                score.toString(),
                Uri.encode(rating)
            )

            val queryParameters = listOfNotNull(
                userBitmapPath?.let {
                    "${Screen.Results.USER_BITMAP_PATH}=${Uri.encode(it)}"
                },
                referenceBitmapPath?.let {
                    "${Screen.Results.REFERENCE_BITMAP_PATH}=${Uri.encode(it)}"
                }
            )

            if (queryParameters.isEmpty()) {
                return baseRoute
            }

            return buildString {
                append(baseRoute)
                append("?")
                append(queryParameters.joinToString("&"))
            }
        }
    }

    object Difficulty {
        val route = Screen.DifficultySelection.route
    }
}
