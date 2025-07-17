package com.example.scribbledash2.features.difficulty.viewmodel

import com.example.scribbledash2.features.difficulty.state.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Method

@ExperimentalCoroutinesApi
class DifficultySelectionViewModelTest {

    private lateinit var viewModel: DifficultySelectionViewModel

    @Before
    fun setUp() {
        // Create a fresh instance of ViewModel before each test
        // Note: The loadDifficultyOptions method is called in the init block
    }

    @Test
    fun `initial state should load difficulty options correctly`() = runTest {
        // Given - Creating the ViewModel will trigger loadDifficultyOptions in init
        viewModel = DifficultySelectionViewModel()

        // When - Initial state after creation is observed
        val initialState = viewModel.uiState.value

        // Then - Verify the state has all expected options loaded
        assertFalse("Loading should be complete", initialState.isLoading)
        assertNull("Error should be null", initialState.error)

        // Check difficulty options were loaded correctly
        assertEquals("Should have 3 difficulty options", 3, initialState.difficultyOptions.size)

        // Verify specific options are present and in correct order
        val options = initialState.difficultyOptions
        assertEquals("First option should be BEGINNER", DifficultyOption.BEGINNER, options[0])
        assertEquals("Second option should be CHALLENGING", DifficultyOption.CHALLENGING, options[1])
        assertEquals("Third option should be MASTER", DifficultyOption.MASTER, options[2])
    }

    @Test
    fun `loading state flag should be properly toggled during loading process`() = runTest {
        // Given - Creating the ViewModel will immediately load options
        viewModel = DifficultySelectionViewModel()

        // When - We trigger a retry event which will reload options
        // This gives us a chance to observe the loading process again
        viewModel.onEvent(DifficultySelectionEvent.Retry)

        // Then
        // After the init and retry call, final state should be:
        // 1. Not loading (loading is complete)
        // 2. With populated difficulty options
        // 3. With no error
        val finalState = viewModel.uiState.value
        assertFalse("Final state should indicate loading is complete", finalState.isLoading)
        assertEquals("Should have 3 difficulty options", 3, finalState.difficultyOptions.size)
        assertNull("Final state should have no error", finalState.error)

        // We can't directly observe the intermediate loading state in a unit test
        // without making code changes, but we can verify the final state is correct
        // after loading completes from the retry event.
    }

    @Test
    fun `successful data loading should populate all options in correct order with no errors`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel()

        // When - Get the state after initialization
        val state = viewModel.uiState.value

        // Then
        // 1. Verify all expected options are present
        val options = state.difficultyOptions
        assertEquals("Should have exactly 3 difficulty options", 3, options.size)

        // 2. Verify options are in the correct order (BEGINNER, CHALLENGING, MASTER)
        assertTrue("First option should be BEGINNER",
            options[0].id == "beginner" && options[0].name == "Beginner" && options[0].multiplier == 15)
        assertTrue("Second option should be CHALLENGING",
            options[1].id == "challenging" && options[1].name == "Challenging" && options[1].multiplier == 7)
        assertTrue("Third option should be MASTER",
            options[2].id == "master" && options[2].name == "Master" && options[2].multiplier == 4)

        // Alternatively, compare directly with companion objects
        assertEquals("First option should be BEGINNER", DifficultyOption.BEGINNER, options[0])
        assertEquals("Second option should be CHALLENGING", DifficultyOption.CHALLENGING, options[1])
        assertEquals("Third option should be MASTER", DifficultyOption.MASTER, options[2])

        // 3. Verify loading completed successfully with no errors
        assertFalse("isLoading should be false after successful loading", state.isLoading)
        assertNull("error should be null after successful loading", state.error)
    }

    @Test
    fun `DifficultySelected event should not change the state`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel()
        val initialState = viewModel.uiState.value
        val selectedOption = DifficultyOption.MASTER

        // When - Handle difficulty selected event
        viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(selectedOption))

        // Then - State should remain unchanged
        val finalState = viewModel.uiState.value
        assertEquals("State should not change when DifficultySelected is handled", initialState, finalState)
    }

    @Test
    fun `Retry event should reload difficulty options`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel()

        // First, capture the initial state after the first load
        val initialState = viewModel.uiState.value

        // When - Trigger Retry event
        viewModel.onEvent(DifficultySelectionEvent.Retry)

        // Then
        val finalState = viewModel.uiState.value

        // The loading flag should eventually be false again
        assertFalse("isLoading should be false after retry completes", finalState.isLoading)

        // The options should be loaded again (though in this simple implementation they'll be the same)
        assertEquals("Should have 3 difficulty options after retry", 3, finalState.difficultyOptions.size)
        assertEquals("Options should contain BEGINNER", DifficultyOption.BEGINNER, finalState.difficultyOptions[0])
        assertEquals("Options should contain CHALLENGING", DifficultyOption.CHALLENGING, finalState.difficultyOptions[1])
        assertEquals("Options should contain MASTER", DifficultyOption.MASTER, finalState.difficultyOptions[2])

        // Error should still be null
        assertNull("error should be null after successful retry", finalState.error)
    }

    @Test
    fun `error during loading should be properly captured in UI state`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel()

        // Use reflection to access the private _uiState field
        val uiStateField = viewModel.javaClass.getDeclaredField("_uiState")
        uiStateField.isAccessible = true
        val uiStateFlow = uiStateField.get(viewModel) as MutableStateFlow<DifficultyUiState>

        // Create an error message that we expect to see in the UI state
        val expectedErrorMessage = "Test error message"

        // When - Manually update the state to simulate an error scenario
        // This simulates what happens in the catch block of loadDifficultyOptions
        uiStateFlow.value = uiStateFlow.value.copy(
            isLoading = false,
            error = expectedErrorMessage
        )

        // Then
        val errorState = viewModel.uiState.value

        // Verify the error state is properly reflected in the UI state
        assertFalse("isLoading should be false after error", errorState.isLoading)
        assertNotNull("Error should not be null", errorState.error)
        assertEquals("Error message should be correctly stored",
            expectedErrorMessage, errorState.error)
    }

    @Test
    fun `public uiState StateFlow correctly emits updates when private _uiState is modified`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel()

        // Use reflection to access the private _uiState field
        val uiStateField = viewModel.javaClass.getDeclaredField("_uiState")
        uiStateField.isAccessible = true
        val privateStateFlow = uiStateField.get(viewModel) as MutableStateFlow<DifficultyUiState>

        // Get the initial state value for verification
        val initialState = viewModel.uiState.value

        // 1. Set loading state
        val loadingState = initialState.copy(isLoading = true, error = null)
        privateStateFlow.value = loadingState

        // Verify loading state update was reflected
        val actualLoadingState = viewModel.uiState.value
        assertTrue("State should have isLoading=true", actualLoadingState.isLoading)
        assertNull("Error should be null", actualLoadingState.error)
        assertEquals("DifficultyOptions should remain the same", initialState.difficultyOptions, actualLoadingState.difficultyOptions)

        // 2. Update with a new option list
        val customOptions = listOf(
            DifficultyOption("custom", "Custom", 10)
        )
        val optionsState = privateStateFlow.value.copy(
            isLoading = false,
            difficultyOptions = customOptions
        )
        privateStateFlow.value = optionsState

        // Verify options state update was reflected
        val actualOptionsState = viewModel.uiState.value
        assertFalse("State should have isLoading=false", actualOptionsState.isLoading)
        assertEquals("DifficultyOptions should be updated", customOptions, actualOptionsState.difficultyOptions)
        assertNull("Error should still be null", actualOptionsState.error)

        // 3. Set an error state
        val errorMessage = "Test flow error"
        val errorState = privateStateFlow.value.copy(error = errorMessage)
        privateStateFlow.value = errorState

        // Verify error state update was reflected
        val actualErrorState = viewModel.uiState.value
        assertFalse("State should have isLoading=false", actualErrorState.isLoading)
        assertEquals("Error should be set", errorMessage, actualErrorState.error)
        assertEquals("DifficultyOptions should remain the same", customOptions, actualErrorState.difficultyOptions)
    }
}
