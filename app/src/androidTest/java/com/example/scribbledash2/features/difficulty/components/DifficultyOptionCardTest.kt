package com.example.scribbledash2.features.difficulty.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.scribbledash2.features.difficulty.state.DifficultyOption
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

/**
 * UI tests for [DifficultyOptionCard] component
 */
class DifficultyOptionCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun difficultyOptionCard_displaysCorrectContent() {
        // Given: A difficulty option
        val difficultyOption = DifficultyOption.BEGINNER

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The card should be displayed with correct accessibility description
        // Since the text elements use clearAndSetSemantics, we can't directly query them
        // Instead, we verify the parent node with the content description exists
        val expectedDescription = "Select ${difficultyOption.name} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_hasCorrectAccessibilityDescription() {
        // Given: A difficulty option
        val difficultyOption = DifficultyOption.CHALLENGING

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The card should have the correct accessibility description
        val expectedDescription = "Select ${difficultyOption.name} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription).assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_invokesCallbackOnClick() {
        // Given: A difficulty option and a mock callback
        val difficultyOption = DifficultyOption.MASTER
        val onDifficultySelected: () -> Unit = mock()

        // When: Setting up the content with the mock callback
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }

        // Then: The card should be clickable
        val cardDescription = "Select ${difficultyOption.name} difficulty level"
        composeTestRule.onNodeWithContentDescription(cardDescription)
            .assertHasClickAction()
            .performClick()

        // And: The callback should be invoked
        verify(onDifficultySelected).invoke()
    }

    /**
     * Since we're using semantics merging in the DifficultyOptionCard,
     * this test ensures we aren't causing unintended semantic tree structure
     */
    @Test
    fun difficultyOptionCard_mergesSemantics() {
        // Given: A difficulty option
        val difficultyOption = DifficultyOption.BEGINNER

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The parent card should have the correct content description
        composeTestRule.onNodeWithContentDescription("Select ${difficultyOption.name} difficulty level")
            .assertIsDisplayed()

        // Since we use clearAndSetSemantics on the Text elements, they shouldn't be directly accessible
        // by their content description, so these assertions should pass
        composeTestRule.onAllNodesWithContentDescription("${difficultyOption.multiplier}×")
            .assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription(difficultyOption.name)
            .assertCountEquals(0)
    }
}
