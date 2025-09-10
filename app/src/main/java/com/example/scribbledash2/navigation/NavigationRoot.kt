package com.example.scribbledash2.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.net.Uri
import com.example.scribbledash2.features.difficulty.presentation.DifficultySelectionScreen
import com.example.scribbledash2.features.drawscreen.presentation.DrawScreen
import com.example.scribbledash2.features.home.presentation.HomeScreen
import com.example.scribbledash2.features.results.presentation.ResultsScreen

/**
 * Defines the available navigation destinations in the app
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object DifficultySelection : Screen("difficulty_selection")
    object Draw : Screen("draw/{difficulty}")
    object Results : Screen("results/{score}/{rating}") {
        const val SCORE = "score"
        const val RATING = "rating"
        const val USER_BITMAP_PATH = "userBitmapPath"
        const val REFERENCE_BITMAP_PATH = "referenceBitmapPath"
        val routeWithArgs =
            "results/{$SCORE}/{$RATING}?$USER_BITMAP_PATH={$USER_BITMAP_PATH}&$REFERENCE_BITMAP_PATH={$REFERENCE_BITMAP_PATH}"
    }

    // Helper method for creating parameterized routes
    fun createRoute(vararg params: String): String {
        var updatedRoute = route
        params.forEach { param ->
            updatedRoute = updatedRoute.replaceFirst("\\{[^}]+\\}".toRegex(), param)
        }
        return updatedRoute
    }
}

/**
 * Extension function to navigate to the Home screen
 */
fun NavHostController.navigateToHome() {
    this.navigate(Screen.Home.route) {
        // Pop up to the home destination and remove everything else from back stack
        popUpTo(Screen.Home.route) { inclusive = true }
    }
}

/**
 * Extension function to navigate to the Difficulty Selection screen
 */
fun NavHostController.navigateToDifficultySelection() {
    this.navigate(Screen.DifficultySelection.route)
}

/**
 * Extension function to navigate to the Draw screen with difficulty parameter
 */
fun NavHostController.navigateToDraw(difficulty: String) {
    this.navigate(Screen.Draw.route.replace("{difficulty}", difficulty))
}

/**
 * Extension function to navigate to the Results screen with score, rating, and optional bitmap paths
 */
fun NavHostController.navigateToResults(
    score: Int,
    rating: String,
    userBitmapPath: String? = null,
    referenceBitmapPath: String? = null,
) {
    val encodedRating = Uri.encode(rating)
    var route = Screen.Results.createRoute(score.toString(), encodedRating)
    val params = mutableListOf<String>()
    userBitmapPath?.let { params.add("${Screen.Results.USER_BITMAP_PATH}=${Uri.encode(it)}") }
    referenceBitmapPath?.let { params.add("${Screen.Results.REFERENCE_BITMAP_PATH}=${Uri.encode(it)}") }
    if (params.isNotEmpty()) {
        route += "?" + params.joinToString("&")
    }
    this.navigate(route)
}

/**
 * Main navigation component for the Scribble Dash app
 */
@Composable
fun NavigationRoot(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onGameModeSelected = {
                    navController.navigateToDifficultySelection()
                }
            )
        }

        composable(route = Screen.DifficultySelection.route) {
            DifficultySelectionScreen(
                onDifficultySelected = { difficulty ->
                    navController.navigateToDraw(difficulty)
                },
                onCloseClicked = {
                    navController.navigateToHome()
                }
            )
        }

        composable(
            route = Screen.Draw.route,
            arguments = listOf(
                navArgument("difficulty") {
                    type = NavType.StringType
                    defaultValue = "beginner"
                }
            )
        ) { backStackEntry ->
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "beginner"
            DrawScreen(
                difficulty = difficulty,
                navController = navController
            )
        }

        composable(
            route = Screen.Results.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.Results.SCORE) { type = NavType.IntType },
                navArgument(Screen.Results.RATING) { type = NavType.StringType },
                navArgument(Screen.Results.USER_BITMAP_PATH) {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument(Screen.Results.REFERENCE_BITMAP_PATH) {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt(Screen.Results.SCORE) ?: 0
            val rating = backStackEntry.arguments?.getString(Screen.Results.RATING) ?: ""
            val userBitmapPath =
                backStackEntry.arguments?.getString(Screen.Results.USER_BITMAP_PATH)
            val referenceBitmapPath =
                backStackEntry.arguments?.getString(Screen.Results.REFERENCE_BITMAP_PATH)
            ResultsScreen(
                score = score,
                rating = rating,
                userBitmapPath = userBitmapPath,
                referenceBitmapPath = referenceBitmapPath
            )
        }
    }
}
