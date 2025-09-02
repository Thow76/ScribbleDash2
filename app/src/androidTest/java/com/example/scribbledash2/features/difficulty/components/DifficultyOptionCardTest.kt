package com.example.scribbledash2.features.difficulty.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

/** UI tests for [DifficultyOptionCard] component */
class DifficultyOptionCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun difficultyOptionCard_displaysCorrectContent() {
        val difficultyOption = DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER)

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_whenClicked_invokesCallback() {
        val difficultyOption = DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING)
        val onDifficultySelected = mock<() -> Unit>()

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .performClick()

        verify(onDifficultySelected).invoke()
    }

    @Test
    fun difficultyOptionCard_hasClickAction() {
        val difficultyOption = DifficultyOptionUi.fromDomain(DifficultyOption.MASTER)

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.displayName} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertHasClickAction()
    }
}
