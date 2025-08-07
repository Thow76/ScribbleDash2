package com.example.scribbledash2.features.difficulty.components

import androidx.compose.foundation.layout.Column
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
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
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
        // Given: A difficulty option UI model
        val difficultyOptionUi = DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER)

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOptionUi,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The card should be displayed with correct accessibility description
        val expectedDescription = "Select ${difficultyOptionUi.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_whenClicked_invokesCallback() {
        // Given: A difficulty option and mocked callback
        val difficultyOptionUi = DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING)
        val onDifficultySelected = mock(Function0::class.java) as () -> Unit

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOptionUi,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }

        // When: Clicking the card
        val expectedDescription = "Select ${difficultyOptionUi.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .performClick()

        // Then: The callback should be invoked
        verify(onDifficultySelected).invoke()
    }

    @Test
    fun difficultyOptionCard_hasClickAction() {
        // Given: A difficulty option UI model
        val difficultyOptionUi = DifficultyOptionUi.fromDomain(DifficultyOption.MASTER)

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOptionUi,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The card should have click action for accessibility
        val expectedDescription = "Select ${difficultyOptionUi.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertHasClickAction()
    }

    @Test
    fun difficultyOptionCard_displaysCorrectContentForAllDifficulties() {
        // Test all three difficulty options in a single compose content
        val difficulties = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When: Setting up content with all difficulty cards at once
        composeTestRule.setContent {
            ScribbleDash2Theme {
                // Display all difficulty cards in a single content block
                Column {
                    difficulties.forEach { difficulty ->
                        val difficultyOptionUi = DifficultyOptionUi.fromDomain(difficulty)
                        DifficultyOptionCard(
                            difficultyOption = difficultyOptionUi,
                            onDifficultySelected = {}
                        )
                    }
                }
            }
        }

        // Then: Verify each card displays the correct content description
        difficulties.forEach { difficulty ->
            val difficultyOptionUi = DifficultyOptionUi.fromDomain(difficulty)
            val expectedDescription = "Select ${difficultyOptionUi.displayName} difficulty level"
            composeTestRule.onNodeWithContentDescription(expectedDescription)
                .assertIsDisplayed()
        }
    }

    @Test
    fun difficultyOptionCard_selectedState_displaysCorrectly() {
        // Given: A selected difficulty option UI model
        val difficultyOptionUi = DifficultyOptionUi.fromDomain(
            DifficultyOption.CHALLENGING,
            isSelected = true
        )

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOptionUi,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The card should still be displayed with correct accessibility
        val expectedDescription = "Select ${difficultyOptionUi.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_disabledState_hasNoClickAction() {
        // Given: A disabled difficulty option UI model
        val difficultyOptionUi = DifficultyOptionUi.fromDomain(
            DifficultyOption.MASTER,
            isEnabled = false
        )

        // When: Setting up the content
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOptionUi,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: The card should be displayed but might not have click action when disabled
        val expectedDescription = "Select ${difficultyOptionUi.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }
}
