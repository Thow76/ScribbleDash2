package com.example.scribbledash2.features.home.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.scribbledash2.features.home.presentation.HomeScreen
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertTrue

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_displaysAllElements() {
        composeTestRule.setContent {
            ScribbleDash2Theme {
                HomeScreen(onGameModeSelected = {})
            }
        }
        // App bar title
        composeTestRule.onNodeWithText("Scribble Dash").assertIsDisplayed()
        // Main headings
        composeTestRule.onNodeWithText("Start drawing!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select game mode").assertIsDisplayed()
        // Game mode card content
        composeTestRule.onNodeWithText("One Round Wonder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quick, single round drawing").assertIsDisplayed()
        // Bottom bar icons
        composeTestRule.onNodeWithContentDescription("Secondary").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Home").assertIsDisplayed()
    }

    @Test
    fun clickingGameMode_invokesCallback() {
        var clicked = false
        composeTestRule.setContent {
            ScribbleDash2Theme {
                HomeScreen(onGameModeSelected = { clicked = true })
            }
        }
        composeTestRule.onNodeWithText("One Round Wonder").performClick()
        assertTrue("Game mode click should invoke callback", clicked)
    }
}
