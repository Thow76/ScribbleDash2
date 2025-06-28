package com.example.scribbledash2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.scribbledash2.core.navigation.Screen
import com.example.scribbledash2.features.home.DifficultySelectionScreen
import com.example.scribbledash2.features.home.HomeScreen
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScribbleDash2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = Screen.Home.route) {
                        // Home Screen
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onNavigateToDifficultySelection = {
                                    navController.navigate(Screen.DifficultySelection.route)
                                },
                                onNavigateToStatistics = {
                                    // For future implementation
                                    // navController.navigate(Screen.Statistics.route)
                                }
                            )
                        }

                        // Difficulty Selection Screen
                        composable(Screen.DifficultySelection.route) {
                            DifficultySelectionScreen(
                                onDifficultySelected = { difficulty ->
                                    navController.navigate(Screen.Draw.createRoute(difficulty))
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // Draw Screen (placeholder for now)
                        composable(
                            route = Screen.Draw.route,
                            arguments = listOf(
                                navArgument("difficulty") {
                                    type = NavType.StringType
                                }
                            )
                        ) { backStackEntry ->
                            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Beginner"
                            // Placeholder for DrawScreen that will be implemented later
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                androidx.compose.material3.Text(
                                    text = "Draw Screen with difficulty: $difficulty",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }

                        // Statistics Screen (placeholder for future implementation)
                        composable(Screen.Statistics.route) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                androidx.compose.material3.Text(
                                    text = "Statistics Screen - Coming soon!",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
