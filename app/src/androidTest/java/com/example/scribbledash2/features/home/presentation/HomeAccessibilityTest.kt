package com.example.scribbledash2.features.home.presentation

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.navigation.compose.ComposeNavigator
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.scribbledash2.features.home.presentation.HomeScreen
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeAccessibilityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun gameModeCard_isClickable() {
        composeTestRule.setContent {
            ScribbleDash2Theme {
                HomeScreen(onGameModeSelected = {})
            }
        }
        // The card title text node should be clickable
        composeTestRule
            .onNodeWithText("One Round Wonder")
            .assert(hasClickAction())
    }

    @Test
    fun gameModeImage_hasContentDescription() {
        composeTestRule.setContent {
            ScribbleDash2Theme {
                HomeScreen(onGameModeSelected = {})
            }
        }
        composeTestRule
            .onNodeWithContentDescription("One Round Wonder image")
            .assertExists()
    }

    @Test
    fun headings_areMarkedAsHeading() {
        composeTestRule.setContent {
            ScribbleDash2Theme {
                HomeScreen(onGameModeSelected = {})
            }
        }
        // Verify "Start drawing!" is a heading
        composeTestRule
            .onNodeWithText("Start drawing!")
            .assertExists()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))

        // Verify "Select game mode" is a heading
        composeTestRule
            .onNodeWithText("Select game mode")
            .assertExists()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun bottomBar_buttons_haveProperContentDescriptions() {
        composeTestRule.setContent {
            ScribbleDash2Theme {
                HomeScreen(onGameModeSelected = {})
            }
        }
        composeTestRule.onNodeWithContentDescription("Secondary").assertExists()
        composeTestRule.onNodeWithContentDescription("Home").assertExists()
    }
}

