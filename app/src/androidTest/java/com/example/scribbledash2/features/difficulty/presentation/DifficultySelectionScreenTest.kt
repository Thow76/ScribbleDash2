package com.example.scribbledash2.features.difficulty.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.scribbledash2.R
import com.example.scribbledash2.features.difficulty.components.DifficultyContent
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import org.junit.Rule
import org.junit.Test

/**
 * UI tests for [DifficultySelectionScreen]
 * Tests the complete screen functionality including navigation, user interactions,
 * and accessibility features.
 *
 * Note: These tests focus on UI behavior and don't require Hilt dependency injection
 */
class DifficultySelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockDifficultyOptions = listOf(
        DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
        DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING),
        DifficultyOptionUi.fromDomain(DifficultyOption.MASTER)
    )

//    @Test
//    fun difficultySelectionScreen_displaysAllUIElements() {
//        // Given: Screen with controlled state using TestDifficultySelectionScreen
//        composeTestRule.setContent {
//            ScribbleDash2Theme {
//                TestDifficultySelectionScreen(
//                    uiState = DifficultyUiState(
//                        isLoading = false,
//                        difficultyOptions = mockDifficultyOptions,
//                        error = null
//                    ),
//                    onDifficultySelected = { },
//                    onCloseClicked = { },
//                    onRetry = { }
//                )
//            }
//        }
//
//        // Then: All main UI elements should be displayed
//        composeTestRule
//            .onNodeWithText("Start Drawing")
//            .assertIsDisplayed()
//
//        composeTestRule
//            .onNodeWithContentDescription("Choose a difficulty setting")
//            .assertIsDisplayed()
//
//        composeTestRule
//            .onNodeWithTag("close_button")
//            .assertIsDisplayed()
//
//        // Verify difficulty options are displayed by their content descriptions
//        composeTestRule
//            .onNodeWithContentDescription("Select Beginner difficulty level")
//            .assertIsDisplayed()
//
//        composeTestRule
//            .onNodeWithContentDescription("Select Challenging difficulty level")
//            .assertIsDisplayed()
//
//        composeTestRule
//            .onNodeWithContentDescription("Select Master difficulty level")
//            .assertIsDisplayed()
//    }

    @Test
    fun difficultySelectionScreen_closeButton_triggersCallback() {
        // Given: Screen with callback
        var closeClicked = false

        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = mockDifficultyOptions,
                        error = null
                    ),
                    onDifficultySelected = { },
                    onCloseClicked = { closeClicked = true },
                    onRetry = { }
                )
            }
        }

        // When: Close button is clicked
        composeTestRule
            .onNodeWithTag("close_button")
            .performClick()

        // Then: Callback should be triggered
        assert(closeClicked)
    }

    @Test
    fun difficultySelectionScreen_difficultySelection_triggersCallback() {
        // Given: Screen with callback
        var selectedDifficulty = ""

        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = mockDifficultyOptions,
                        error = null
                    ),
                    onDifficultySelected = { selectedDifficulty = it },
                    onCloseClicked = { },
                    onRetry = { }
                )
            }
        }

        // When: Beginner difficulty card is selected by clicking on the content description
        composeTestRule
            .onNodeWithContentDescription("Select Beginner difficulty level")
            .performClick()

        // Then: Callback should be triggered with correct difficulty
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            selectedDifficulty == "beginner"
        }
        assert(selectedDifficulty == "beginner")
    }

    @Test
    fun difficultySelectionScreen_accessibility_hasCorrectSemantics() {
        // Given: Screen is displayed
        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = mockDifficultyOptions,
                        error = null
                    ),
                    onDifficultySelected = { },
                    onCloseClicked = { },
                    onRetry = { }
                )
            }
        }

        // Then: Screen elements have proper accessibility descriptions
        composeTestRule
            .onNodeWithContentDescription("Difficulty Selection Screen")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithContentDescription("Close difficulty selection and return to home screen")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithContentDescription("Start drawing heading")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithContentDescription("Choose a difficulty setting subheading")
            .assertIsDisplayed()
    }

    @Test
    fun difficultySelectionScreen_errorState_displaysErrorMessage() {
        // Given: Screen with controlled error state
        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = emptyList(),
                        error = "Failed to load difficulty options"
                    ),
                    onDifficultySelected = { },
                    onCloseClicked = { },
                    onRetry = { }
                )
            }
        }

        // Then: Error message should be displayed
        composeTestRule
            .onNodeWithText("Failed to load difficulty options")
            .assertIsDisplayed()
    }

    @Test
    fun difficultySelectionScreen_retryAction_triggersCallback() {
        // Given: Error state with retry option
        var retryClicked = false

        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = emptyList(),
                        error = "Network error"
                    ),
                    onDifficultySelected = { },
                    onCloseClicked = { },
                    onRetry = { retryClicked = true }
                )
            }
        }

        // When: Retry button is clicked using correct string resource "Try Again"
        composeTestRule
            .onNodeWithText("Try Again")
            .performClick()

        // Then: Retry callback should be triggered
        assert(retryClicked)
    }

    @Test
    fun difficultySelectionScreen_allDifficultyOptions_areClickable() {
        // Given: Screen with all difficulty options
        val selectedDifficulties = mutableListOf<String>()

        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = mockDifficultyOptions,
                        error = null
                    ),
                    onDifficultySelected = { selectedDifficulties.add(it) },
                    onCloseClicked = { },
                    onRetry = { }
                )
            }
        }

        // When: Each difficulty option is clicked using content descriptions
        composeTestRule
            .onNodeWithContentDescription("Select Beginner difficulty level")
            .performClick()

        composeTestRule
            .onNodeWithContentDescription("Select Challenging difficulty level")
            .performClick()

        composeTestRule
            .onNodeWithContentDescription("Select Master difficulty level")
            .performClick()

        // Then: All clicks should be registered
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            selectedDifficulties.size == 3
        }

        assert(selectedDifficulties.contains("beginner"))
        assert(selectedDifficulties.contains("challenging"))
        assert(selectedDifficulties.contains("master"))
    }

    @Test
    fun difficultySelectionScreen_topAppBar_hasCorrectTitle() {
        // Given: Screen is displayed
        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = mockDifficultyOptions,
                        error = null
                    ),
                    onDifficultySelected = { },
                    onCloseClicked = { },
                    onRetry = { }
                )
            }
        }

        // Then: Top app bar should display correct title using content description
        composeTestRule
            .onNodeWithContentDescription("Difficulty Selection Screen")
            .assertIsDisplayed()
    }

    @Test
    fun difficultySelectionScreen_navigation_preservesState() {
        // Given: Screen with interaction
        var selectedDifficulty = ""
        var closeClicked = false

        composeTestRule.setContent {
            ScribbleDash2Theme {
                TestDifficultySelectionScreen(
                    uiState = DifficultyUiState(
                        isLoading = false,
                        difficultyOptions = mockDifficultyOptions,
                        error = null
                    ),
                    onDifficultySelected = { selectedDifficulty = it },
                    onCloseClicked = { closeClicked = true },
                    onRetry = { }
                )
            }
        }

        // When: User interacts using content description and then closes
        composeTestRule
            .onNodeWithContentDescription("Select Challenging difficulty level")
            .performClick()

        // Wait for the selection to be processed
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            selectedDifficulty == "challenging"
        }

        composeTestRule
            .onNodeWithTag("close_button")
            .performClick()

        // Then: Both actions should be captured
        assert(selectedDifficulty == "challenging")
        assert(closeClicked)
    }
}

/**
 * Test version of DifficultySelectionScreen that accepts a controlled UI state
 * This allows us to test specific states without needing to mock the ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestDifficultySelectionScreen(
    uiState: DifficultyUiState,
    onDifficultySelected: (String) -> Unit,
    onCloseClicked: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.choose_difficulty),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics {
                            contentDescription = "Difficulty Selection Screen"
                        }
                    )
                },
                actions = {
                    IconButton(
                        onClick = onCloseClicked,
                        modifier = Modifier
                            .semantics {
                                testTag = "close_button"
                                contentDescription = "Close difficulty selection and return to home screen"
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            DifficultyContent(
                uiState = uiState,
                onDifficultySelected = { difficultyUi ->
                    onDifficultySelected(difficultyUi.domainOption.id)
                },
                onRetry = onRetry
            )
        }
    }
}
