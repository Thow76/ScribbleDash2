//package com.example.scribbledash2.navigation
//
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.ComposeNavigator
//import androidx.navigation.testing.TestNavHostController
//import androidx.test.ext.junit.runners.AndroidJUnit4
//import androidx.test.core.app.ApplicationProvider
//import org.junit.Rule
//import org.junit.Test
//import org.junit.runner.RunWith
//import com.example.scribbledash2.navigation.Screen
//import org.junit.Assert.assertEquals
//
//@RunWith(AndroidJUnit4::class)
//class NavigationTest {
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    private lateinit var navController: TestNavHostController
//
//    private fun setUpNavHost(startDestination: String) {
//        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
//        navController = TestNavHostController(context)
//        navController.navigatorProvider.addNavigator(ComposeNavigator())
//
//        composeTestRule.setContent {
//            NavHost(
//                navController = navController,
//                startDestination = startDestination
//            ) {
//                composable(Screen.Home.route) {}
//                composable(Screen.DifficultySelection.route) {}
//                composable(Screen.Draw.route) {}
//            }
//        }
//    }
//
//    @Test
//    fun startDestination_isHome() {
//        setUpNavHost(Screen.Home.route)
//        assertEquals(
//            "Start destination should be Home",
//            Screen.Home.route,
//            navController.currentDestination?.route
//        )
//    }
//
//    @Test
//    fun navigateToDifficultySelection_changesBackStack() {
//        setUpNavHost(Screen.Home.route)
//        navController.navigateToDifficultySelection()
//        assertEquals(
//            "NavigateToDifficultySelection should go to DifficultySelection",
//            Screen.DifficultySelection.route,
//            navController.currentDestination?.route
//        )
//    }
//
//    @Test
//    fun navigateToDraw_appendsDifficultyParameter() {
//        setUpNavHost(Screen.Home.route)
//        val difficulty = "hard"
//        navController.navigateToDraw(difficulty)
//        assertEquals(
//            "NavigateToDraw should go to draw route with param",
//            Screen.Draw.route.replace("{difficulty}", difficulty),
//            navController.currentDestination?.route
//        )
//    }
//
//    @Test
//    fun navigateToHome_popsUpToHome() {
//        setUpNavHost(Screen.Home.route)
//        // Navigate to another destination first
//        navController.navigateToDifficultySelection()
//        // Now pop back to Home
//        navController.navigateToHome()
//        assertEquals(
//            "NavigateToHome should return to Home",
//            Screen.Home.route,
//            navController.currentDestination?.route
//        )
//    }
//}
