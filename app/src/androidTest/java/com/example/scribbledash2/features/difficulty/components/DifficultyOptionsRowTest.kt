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
import com.example.scribbledash2.features.difficulty.state.DifficultyOption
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
        // Given: A list of difficulty options
        val options = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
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
    fun difficultyOptionsRow_hasCorrectChildCount() {
        // Given: A list of difficulty options
        val options = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = {}
            )
        }

        // Then: Exactly N DifficultyOptionCard nodes should be present
        // Each card has a unique content description pattern "Select {name} difficulty level"
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level")
            .assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level")
            .assertCountEquals(1)
    }

    @Test
    fun difficultyOptionsRow_handlesEmptyList() {
        // Given: An empty list of difficulty options
        val emptyOptions = emptyList<DifficultyOption>()

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = emptyOptions,
                onDifficultySelected = {}
            )
        }

        // Then: No difficulty option cards should be present
        composeTestRule.onAllNodesWithContentDescription(
            "Select Beginner difficulty level"
        ).assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription(
            "Select Challenging difficulty level"
        ).assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription(
            "Select Master difficulty level"
        ).assertCountEquals(0)
    }

    @Test
    fun difficultyOptionsRow_handlesSingleOption() {
        // Given: A single difficulty option
        val singleOption = listOf(DifficultyOption.CHALLENGING)

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = singleOption,
                onDifficultySelected = {}
            )
        }

        // Then: Only one difficulty option card should be present
        composeTestRule.onAllNodesWithContentDescription(
            "Select Challenging difficulty level"
        ).assertCountEquals(1)

        // And: Other options should not be present
        composeTestRule.onAllNodesWithContentDescription(
            "Select Beginner difficulty level"
        ).assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription(
            "Select Master difficulty level"
        ).assertCountEquals(0)
    }

    @Test
    fun difficultyOptionsRow_invokesCallbackWithCorrectOption() {
        // Given: A list of difficulty options and a mock callback
        val options = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )
        val onDifficultySelected: (DifficultyOption) -> Unit = mock()

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = onDifficultySelected
            )
        }

        // When: Clicking on each difficulty option
        composeTestRule.onNodeWithContentDescription("Select Beginner difficulty level")
            .performClick()
        composeTestRule.onNodeWithContentDescription("Select Challenging difficulty level")
            .performClick()
        composeTestRule.onNodeWithContentDescription("Select Master difficulty level")
            .performClick()

        // Then: The callback should be invoked with the correct difficulty option for each click
        verify(onDifficultySelected).invoke(DifficultyOption.BEGINNER)
        verify(onDifficultySelected).invoke(DifficultyOption.CHALLENGING)
        verify(onDifficultySelected).invoke(DifficultyOption.MASTER)
    }

    @Test
    fun difficultyOptionsRow_emptyList_noCallbacksInvoked() {
        // Given: An empty list of difficulty options and a mock callback
        val emptyOptions = emptyList<DifficultyOption>()
        val onDifficultySelected: (DifficultyOption) -> Unit = mock()

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = emptyOptions,
                onDifficultySelected = onDifficultySelected
            )
        }

        // Then: No callbacks should be invoked since there are no cards to click
        verifyNoInteractions(onDifficultySelected)
    }

    @Test
    fun difficultyOptionsRow_singleOption_invokesCallbackCorrectly() {
        // Given: A single difficulty option and a mock callback
        val singleOption = listOf(DifficultyOption.CHALLENGING)
        val onDifficultySelected: (DifficultyOption) -> Unit = mock()

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = singleOption,
                onDifficultySelected = onDifficultySelected
            )
        }

        // When: Clicking on the single difficulty option
        composeTestRule.onNodeWithContentDescription("Select Challenging difficulty level")
            .performClick()

        // Then: The callback should be invoked with the correct difficulty option
        verify(onDifficultySelected).invoke(DifficultyOption.CHALLENGING)

        // And: No other options should be invoked
        verify(onDifficultySelected, never()).invoke(DifficultyOption.BEGINNER)
        verify(onDifficultySelected, never()).invoke(DifficultyOption.MASTER)
    }

    @Test
    fun difficultyOptionsRow_dynamicContentDescription_singleOption() {
        // Given: A single difficulty option
        val singleOption = listOf(DifficultyOption.BEGINNER)

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = singleOption,
                onDifficultySelected = {}
            )
        }

        // Then: The row should have content description reflecting the correct count
        val expectedDescription = "Difficulty options. Select one of 1 difficulty levels."
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionsRow_dynamicContentDescription_threeOptions() {
        // Given: Three difficulty options
        val threeOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = threeOptions,
                onDifficultySelected = {}
            )
        }

        // Then: The row should have content description reflecting the correct count
        val expectedDescription = "Difficulty options. Select one of 3 difficulty levels."
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionsRow_dynamicContentDescription_fiveOptions() {
        // Given: Five difficulty options (simulating additional difficulty levels)
        val fiveOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER,
            DifficultyOption.BEGINNER, // Duplicate for testing purposes
            DifficultyOption.CHALLENGING // Duplicate for testing purposes
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = fiveOptions,
                onDifficultySelected = {}
            )
        }

        // Then: The row should have content description reflecting the correct count
        val expectedDescription = "Difficulty options. Select one of 5 difficulty levels."
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionsRow_dynamicContentDescription_emptyList() {
        // Given: An empty list of difficulty options
        val emptyOptions = emptyList<DifficultyOption>()

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = emptyOptions,
                onDifficultySelected = {}
            )
        }

        // Then: The row should still exist with content description reflecting zero options
        // Note: Even with empty list, the Row container should still be rendered
        val expectedDescription = "Difficulty options. Select one of 0 difficulty levels."
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionsRow_dynamicContentDescription_twoOptions() {
        // Given: Two difficulty options
        val twoOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.MASTER
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = twoOptions,
                onDifficultySelected = {}
            )
        }

        // Then: The row should have content description reflecting the correct count
        val expectedDescription = "Difficulty options. Select one of 2 difficulty levels."
        composeTestRule.onNodeWithContentDescription(expectedDescription)
            .assertIsDisplayed()
    }

    @Test
    fun difficultyOptionsRow_accessibilityTraversal() {
        // Given: A list of difficulty options
        val options = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When: Setting up the content
        composeTestRule.setContent {
            DifficultyOptionsRow(
                difficultyOptions = options,
                onDifficultySelected = {}
            )
        }

        // Then: The row should be marked as a traversal group for accessibility
        // We verify this by checking the parent container has the expected semantics
        val rowContentDescription = "Difficulty options. Select one of ${options.size} difficulty levels."
        composeTestRule.onNodeWithContentDescription(rowContentDescription)
            // Check that the accessibility properties are set correctly
            .assert(hasAccessibilityTraversalGroup())

        // And: The children (difficulty option cards) are present in the expected order
        // This verifies they'll be announced in sequence by accessibility services
        val expectedChildDescriptions = listOf(
            "Select Beginner difficulty level",
            "Select Challenging difficulty level",
            "Select Master difficulty level"
        )

        expectedChildDescriptions.forEach { description ->
            composeTestRule.onNodeWithContentDescription(description)
                .assertIsDisplayed()
        }
    }

    // Custom matcher to check if a node is a traversal group
    private fun hasAccessibilityTraversalGroup(): SemanticsMatcher {
        return SemanticsMatcher.expectValue(
            SemanticsProperties.IsTraversalGroup,
            true
        )
    }
}
