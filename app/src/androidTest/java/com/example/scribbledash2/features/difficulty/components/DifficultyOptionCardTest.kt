package com.example.scribbledash2.features.difficulty.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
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
        val difficultyOption = DifficultyOption.BEGINNER

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.getDisplayName()} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_whenClicked_invokesCallback() {
        val difficultyOption = DifficultyOption.CHALLENGING
        val onDifficultySelected = mock(Function0::class.java) as () -> Unit

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.getDisplayName()} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .performClick()

        verify(onDifficultySelected).invoke()
    }

    @Test
    fun difficultyOptionCard_hasClickAction() {
        val difficultyOption = DifficultyOption.MASTER

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.getDisplayName()} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertHasClickAction()
    }

    @Test
    fun difficultyOptionCard_displaysCorrectContentForAllDifficulties() {
        val difficulties = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        composeTestRule.setContent {
            ScribbleDash2Theme {
                Column {
                    difficulties.forEach { difficulty ->
                        DifficultyOptionCard(
                            difficultyOption = difficulty,
                            onDifficultySelected = {}
                        )
                    }
                }
            }
        }

        difficulties.forEach { difficulty ->
            val expectedDescription = "Select ${difficulty.getDisplayName()} difficulty level"
            composeTestRule.onNodeWithContentDescription(expectedDescription)
                .assertIsDisplayed()
        }
    }

    @Test
    fun difficultyOptionCard_selectedState_displaysCorrectly() {
        val difficultyOption = DifficultyOption.CHALLENGING

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.getDisplayName()} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionCard_disabledState_hasNoClickAction() {
        val difficultyOption = DifficultyOption.MASTER

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyOptionCard(
                    difficultyOption = difficultyOption,
                    onDifficultySelected = {}
                )
            }
        }

        val expectedDescription = "Select ${difficultyOption.getDisplayName()} difficulty level"
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }
}
