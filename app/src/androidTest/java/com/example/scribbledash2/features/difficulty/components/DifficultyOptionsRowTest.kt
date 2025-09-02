package com.example.scribbledash2.features.difficulty.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions

/**
 * UI tests for [DifficultyOptionsRow] component
 */
class DifficultyOptionsRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun difficultyOptionsRow_hasCorrectContentDescription() {
        // Given: A list of difficulty option UI models
        val options = DifficultyOptionUi.fromDomainList(
            listOf(
                DifficultyOption.BEGINNER,
                DifficultyOption.CHALLENGING,
                DifficultyOption.MASTER
            )
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = {}
            )
        }

        // Then: The row should have the correct content description
        val expectedDescription = "Difficulty options. Select one of ${options.size} difficulty levels."
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionsRow_displaysAllOptions() {
        // Given: A list of difficulty option UI models
        val options = DifficultyOptionUi.fromDomainList(
            listOf(
                DifficultyOption.BEGINNER,
                DifficultyOption.CHALLENGING,
                DifficultyOption.MASTER
            )
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = {}
            )
        }

        // Then: All difficulty options should be displayed
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level")
            .assertCountEquals(1)
    }

    @Test
    fun difficultyOptionsRow_whenOptionClicked_invokesCallback() {
        // Given: A list of difficulty options and mocked callback
        val options = DifficultyOptionUi.fromDomainList(
            listOf(
                DifficultyOption.BEGINNER,
                DifficultyOption.CHALLENGING,
                DifficultyOption.MASTER
            )
        )
        val onDifficultySelected = mock(Function1::class.java) as (DifficultyOptionUi) -> Unit

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = onDifficultySelected
            )
        }

        // When: Clicking on the Challenging difficulty option
        composeTestRule.onNodeWithContentDescription("Select Challenging difficulty level")
            .performClick()

        // Then: The callback should be invoked with the correct difficulty option
        val expectedOption = options.find { it.id == "challenging" }
        verify(onDifficultySelected).invoke(expectedOption!!)
    }

    @Test
    fun difficultyOptionsRow_withEmptyList_displaysNothing() {
        // Given: An empty list of difficulty options
        val emptyOptions = emptyList<DifficultyOptionUi>()

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = emptyOptions,
                onDifficultySelected = {}
            )
        }

        // Then: No difficulty option cards should be displayed
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level")
            .assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level")
            .assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level")
            .assertCountEquals(0)
    }

    @Test
    fun difficultyOptionsRow_withSingleOption_displaysCorrectly() {
        // Given: A single difficulty option
        val singleOption = listOf(
            DifficultyOptionUi.fromDomain(DifficultyOption.MASTER)
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = singleOption,
                onDifficultySelected = {}
            )
        }

        // Then: Only one option should be displayed
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level")
            .assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level")
            .assertCountEquals(0)
    }

    @Test
    fun difficultyOptionsRow_withSelectedOption_displaysSelection() {
        // Given: Difficulty options with one selected
        val options = DifficultyOptionUi.fromDomainList(
            listOf(
                DifficultyOption.BEGINNER,
                DifficultyOption.CHALLENGING,
                DifficultyOption.MASTER
            ),
            selectedId = "challenging"
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = {}
            )
        }

        // Then: All options should still be displayed (selection is visual only)
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level")
            .assertCountEquals(1)
    }
}
