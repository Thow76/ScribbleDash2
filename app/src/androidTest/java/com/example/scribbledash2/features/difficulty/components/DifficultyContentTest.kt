package com.example.scribbledash2.features.difficulty.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi

import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

/**
 * UI tests for [DifficultyContent] component
 */
class DifficultyContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockDifficultyOptions = listOf(
        DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
        DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING),
        DifficultyOptionUi.fromDomain(DifficultyOption.MASTER)
    )

    private val defaultUiState = DifficultyUiState(
        isLoading = false,
        difficultyOptions = mockDifficultyOptions
    )

    @Test
    fun difficultyContent_displaysMainTitle() {
        // Given: DifficultyContent with default state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: Main title should be displayed
        composeTestRule.onNodeWithText("Start drawing!")
            .assertIsDisplayed()
    }

    @Test
    fun difficultyContent_displaysSubtitle() {
        // Given: DifficultyContent with default state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: Subtitle should be displayed
        composeTestRule.onNodeWithText("Choose a difficulty setting")
            .assertIsDisplayed()
    }

    @Test
    fun difficultyContent_hasCorrectAccessibilityAnnotations() {
        // Given: DifficultyContent with default state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: Screen should have proper accessibility description
        composeTestRule.onNodeWithContentDescription(
            "Difficulty selection screen. Choose between Beginner, Challenging, or Master difficulty."
        ).assertIsDisplayed()

        // And: Headings should have proper accessibility descriptions
        composeTestRule.onNodeWithContentDescription("Start drawing heading")
            .assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Choose a difficulty setting subheading")
            .assertIsDisplayed()

        // And: Difficulty options container should have description
        composeTestRule.onNodeWithContentDescription("Difficulty options")
            .assertIsDisplayed()
    }

    @Test
    fun difficultyContent_displaysAllDifficultyOptions() {
        // Given: DifficultyContent with default state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: All difficulty options should be accessible via their content descriptions
        composeTestRule.onNodeWithContentDescription("Select Beginner difficulty level").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Select Challenging difficulty level").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Select Master difficulty level").assertIsDisplayed()

        // And: Verify the correct count of difficulty cards
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level").assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Challenging difficulty level").assertCountEquals(1)
        composeTestRule.onAllNodesWithContentDescription("Select Master difficulty level").assertCountEquals(1)
    }

    @Test
    fun difficultyContent_handlesDifficultySelection() {
        // Given: A mock callback for difficulty selection
        val onDifficultySelected: (DifficultyOptionUi) -> Unit = mock()

        // When: Setting up the content with the mock callback
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }

        // When: Clicking on the Beginner difficulty option using content description
        composeTestRule.onNodeWithContentDescription("Select Beginner difficulty level").performClick()

        // Then: The callback should be invoked with the Beginner option
        verify(onDifficultySelected).invoke(
            mockDifficultyOptions.find { it.domainOption == DifficultyOption.BEGINNER }!!
        )
    }

    @Test
    fun difficultyContent_handlesEmptyDifficultyList() {
        // Given: UI state with empty difficulty options
        val emptyUiState = DifficultyUiState(
            isLoading = false,
            difficultyOptions = emptyList()
        )

        // When: Setting up the content with empty state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = emptyUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: Title and subtitle should still be displayed
        composeTestRule.onNodeWithText("Start drawing!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Choose a difficulty setting").assertIsDisplayed()

        // And: No difficulty options should be displayed
        composeTestRule.onAllNodesWithText("Beginner").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Challenging").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Master").assertCountEquals(0)
    }

    @Test
    fun difficultyContent_handlesLoadingState() {
        // Given: UI state in loading state
        val loadingUiState = DifficultyUiState(
            isLoading = true,
            difficultyOptions = mockDifficultyOptions
        )

        // When: Setting up the content with loading state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = loadingUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: Content should still be displayed (no loading indicator currently implemented)
        composeTestRule.onNodeWithText("Start drawing!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Choose a difficulty setting").assertIsDisplayed()

        // Note: If you implement loading indicators in the future,
        // this test should be updated to verify loading state behavior
    }

    @Test
    fun difficultyContent_hasCorrectCollectionInfo() {
        // Given: DifficultyContent with default state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = {}
                )
            }
        }

        // Then: Difficulty options row should have collection information
        composeTestRule.onNodeWithContentDescription(
            "Difficulty options. Select one of 3 difficulty levels."
        ).assertIsDisplayed()
    }

    @Test
    fun difficultyContent_allDifficultyCardsAreClickable() {
        // Given: A mock callback for difficulty selection
        val onDifficultySelected: (DifficultyOptionUi) -> Unit = mock()

        // When: Setting up the content with the mock callback
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = defaultUiState,
                    onDifficultySelected = onDifficultySelected
                )
            }
        }

        // When: Clicking on each difficulty option using their content descriptions
        composeTestRule.onNodeWithContentDescription("Select Beginner difficulty level").performClick()
        composeTestRule.onNodeWithContentDescription("Select Challenging difficulty level").performClick()
        composeTestRule.onNodeWithContentDescription("Select Master difficulty level").performClick()

        // Then: The callback should be invoked for each option
        verify(onDifficultySelected).invoke(DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER))
        verify(onDifficultySelected).invoke(DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING))
        verify(onDifficultySelected).invoke(DifficultyOptionUi.fromDomain(DifficultyOption.MASTER))
    }

    @Test
    fun difficultyContent_displaysErrorStateAndRetry() {
        // Given: a UI state with an error message and retry callback
        val testError = "Test error"
        val onRetry: () -> Unit = mock()
        val errorUiState = DifficultyUiState(
            isLoading = false,
            difficultyOptions = emptyList(),
            error = testError
        )

        // When: setting content with error state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                DifficultyContent(
                    uiState = errorUiState,
                    onDifficultySelected = {},
                    onRetry = onRetry
                )
            }
        }

        // Then: error message and its content description are displayed
        composeTestRule.onNodeWithText(testError).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Error: $testError").assertIsDisplayed()

        // And: retry button is displayed and clickable
        composeTestRule.onNodeWithContentDescription("Try again button").assertIsDisplayed().performClick()
        verify(onRetry).invoke()

        // And: normal difficulty options are not shown
        composeTestRule.onAllNodesWithContentDescription("Difficulty options").assertCountEquals(0)
        composeTestRule.onAllNodesWithContentDescription("Select Beginner difficulty level").assertCountEquals(0)
    }
}
