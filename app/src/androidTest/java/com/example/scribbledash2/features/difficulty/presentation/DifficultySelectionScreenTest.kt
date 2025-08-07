package com.example.scribbledash2.features.difficulty.presentation

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

/**
 * UI tests for [DifficultySelectionScreen]
 */
class DifficultySelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Create a fake view model state for testing with proper UI models
    private val testUiState = MutableStateFlow(
        DifficultyUiState(
            isLoading = false,
            difficultyOptions = DifficultyOptionUi.fromDomainList(
                listOf(
                    DifficultyOption.BEGINNER,
                    DifficultyOption.CHALLENGING,
                    DifficultyOption.MASTER
                )
            )
        )
    )

    @Test
    fun topAppBar_isDisplayed_withCorrectElements() {
        // Given: A controlled UI state with difficulty options

        // When: Setting up the content with our state flow
        composeTestRule.setContent {
            // Use the real screen but provide our test uiState directly
            DifficultySelectionScreenWithFakes(
                uiState = testUiState,
                onDifficultySelected = {},
                onCloseClicked = {},
                onEvent = {}
            )
        }

        // Then: The TopAppBar title should be displayed
        composeTestRule.onNodeWithContentDescription("Difficulty Selection Screen")
            .assertIsDisplayed()

        // And: The close button should be displayed
        composeTestRule.onNodeWithContentDescription("Close difficulty selection and return to home screen")
            .assertIsDisplayed()
    }

    @Test
    fun closeButton_whenClicked_invokesCallback() {
        // Given: A mocked close button callback
        val onCloseClicked = Mockito.mock(Function0::class.java) as () -> Unit

        // When: Setting up the content with our test state and the mocked callback
        composeTestRule.setContent {
            DifficultySelectionScreenWithFakes(
                uiState = testUiState,
                onDifficultySelected = {},
                onCloseClicked = onCloseClicked,
                onEvent = {}
            )
        }

        // When: Clicking the close button
        composeTestRule.onNodeWithContentDescription("Close difficulty selection and return to home screen")
            .performClick()

        // Then: The onCloseClicked callback should be invoked
        Mockito.verify(onCloseClicked).invoke()
    }

    @Test
    fun difficultySelection_whenDifficultySelected_invokesCallbackWithCorrectId() {
        // Given: A mocked difficulty selection callback
        val onDifficultySelected = Mockito.mock(Function1::class.java) as (String) -> Unit

        // When: Setting up the content with our test state and the mocked callback
        composeTestRule.setContent {
            DifficultySelectionScreenWithFakes(
                uiState = testUiState,
                onDifficultySelected = onDifficultySelected,
                onCloseClicked = {},
                onEvent = {}
            )
        }

        // When: Clicking on the Beginner difficulty option
        composeTestRule.onNodeWithContentDescription("Select Beginner difficulty level")
            .performClick()

        // Then: The onDifficultySelected callback should be invoked with the correct difficulty ID
        Mockito.verify(onDifficultySelected).invoke(DifficultyOption.BEGINNER.id)
    }

    @Test
    fun loadingState_hidesContentAndMaintainsHeader() {
        // Given: A UI state with loading = true
        val loadingState = MutableStateFlow(
            DifficultyUiState(
                isLoading = true,
                difficultyOptions = emptyList()
            )
        )

        // When: Setting up the content with loading state
        composeTestRule.setContent {
            DifficultySelectionScreenWithFakes(
                uiState = loadingState,
                onDifficultySelected = {},
                onCloseClicked = {},
                onEvent = {}
            )
        }

        // Then: The screen title should be visible
        composeTestRule.onNodeWithContentDescription("Start drawing heading")
            .assertIsDisplayed()

        // And: No actual difficulty option cards should be shown during loading
        // Note: The container may still be present, but it shouldn't contain any difficulty option cards
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level")
            .assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level")
            .assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level")
            .assertCountEquals(0)

        // And: No error message should be shown during loading
        // This is a negative assertion - we're checking that error elements are NOT present
        composeTestRule.onAllNodesWithText("Try Again")
            .assertCountEquals(0)
    }

    @Test
    fun errorState_displaysErrorMessageAndRetryButton() {
        // Given: A UI state with an error
        val errorState = MutableStateFlow(
            DifficultyUiState(
                isLoading = false,
                difficultyOptions = emptyList(),
                error = "Failed to load difficulty options"
            )
        )

        // When: Setting up the content with error state
        composeTestRule.setContent {
            DifficultySelectionScreenWithFakes(
                uiState = errorState,
                onDifficultySelected = {},
                onCloseClicked = {},
                onEvent = {}
            )
        }

        // Then: An error card should be displayed with the error content description
        // Note: Using onNodeWithContentDescription instead of onNodeWithText since ErrorMessage
        // uses a contentDescription with the error message
        composeTestRule.onNodeWithContentDescription(
            "Error: Failed to load difficulty options"
        ).assertIsDisplayed()

        // And: Verify the retry button is displayed with its content description
        composeTestRule.onNodeWithContentDescription("Try again button")
            .assertIsDisplayed()
    }

    @Test
    fun errorState_retryButtonInvokesRetryEvent() {
        // Given: A UI state with an error and a mock event handler
        val errorState = MutableStateFlow(
            DifficultyUiState(
                isLoading = false,
                difficultyOptions = emptyList(),
                error = "Failed to load difficulty options"
            )
        )

        val onEvent = Mockito.mock(Function1::class.java) as (DifficultySelectionEvent) -> Unit

        // When: Setting up the content with error state
        composeTestRule.setContent {
            DifficultySelectionScreenWithFakes(
                uiState = errorState,
                onDifficultySelected = {},
                onCloseClicked = {},
                onEvent = onEvent
            )
        }

        // When: Clicking the retry button - use the exact content description from strings.xml
        composeTestRule.onNodeWithContentDescription("Try again button").performClick()

        // Then: The retry event should be dispatched
        Mockito.verify(onEvent).invoke(DifficultySelectionEvent.Retry)
    }

    @Test
    fun emptyState_displaysNoOptionsMessage() {
        // Given: A UI state with empty difficulty options
        val emptyState = MutableStateFlow(
            DifficultyUiState(
                isLoading = false,
                difficultyOptions = emptyList(),
                error = null
            )
        )

        // When: Setting up the content with empty state
        composeTestRule.setContent {
            DifficultySelectionScreenWithFakes(
                uiState = emptyState,
                onDifficultySelected = {},
                onCloseClicked = {},
                onEvent = {}
            )
        }

        // Then: A message indicating no options are available should be displayed
        composeTestRule.onNodeWithText("No difficulty options available")
            .assertIsDisplayed()
    }
}
