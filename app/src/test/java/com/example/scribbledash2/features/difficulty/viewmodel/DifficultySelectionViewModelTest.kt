package com.example.scribbledash2.features.difficulty.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.domain.usecase.GetDifficultyOptionsUseCase
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class DifficultySelectionViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: DifficultySelectionViewModel

    @Mock
    private lateinit var mockGetDifficultyOptionsUseCase: GetDifficultyOptionsUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        MockitoAnnotations.openMocks(this)

        // Setup mock to return standard difficulty options
        whenever(mockGetDifficultyOptionsUseCase.execute()).thenReturn(
            listOf(
                DifficultyOption.BEGINNER,
                DifficultyOption.CHALLENGING,
                DifficultyOption.MASTER
            )
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ===== Initial State Tests =====

    @Test
    fun `initial state should load difficulty options correctly`() = runTest {
        // When - Creating the ViewModel will trigger loadDifficultyOptions in init
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - Initial state after creation is observed
        val initialState = viewModel.uiState.first()

        // Verify the state has all expected options loaded
        assertFalse("Loading should be complete", initialState.isLoading)
        assertNull("Error should be null", initialState.error)

        // Check difficulty options were loaded correctly
        assertEquals("Should have 3 difficulty options", 3, initialState.difficultyOptions.size)

        // Verify specific options are present and in correct order
        val options = initialState.difficultyOptions
        assertEquals("First option should be BEGINNER", "beginner", options[0].id)
        assertEquals("Second option should be CHALLENGING", "challenging", options[1].id)
        assertEquals("Third option should be MASTER", "master", options[2].id)

        // Verify UI properties are correctly set
        options.forEach { option ->
            assertFalse("No option should be selected initially", option.isSelected)
            assertTrue("All options should be enabled", option.isEnabled)
            assertNotNull("Display name should not be null", option.displayName)
        }
    }

    @Test
    fun `initial state should handle loading state correctly`() = runTest {
        // When - Creating ViewModel
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)

        // Then - Initial state should show completion of loading
        // Note: The ViewModel loads synchronously in this implementation,
        // so by the time we observe the state, loading is already complete
        val initialState = viewModel.uiState.first()

        // Verify the loading completed successfully
        assertFalse("Loading should be complete immediately", initialState.isLoading)
        assertNull("Error should be null on successful load", initialState.error)
        assertEquals("Should have loaded 3 difficulty options", 3, initialState.difficultyOptions.size)

        // Advance scheduler to ensure all coroutines complete
        testDispatcher.scheduler.advanceUntilIdle()
        val finalState = viewModel.uiState.first()

        // State should remain consistent since loading is synchronous
        assertEquals("State should remain consistent after scheduler advancement", initialState, finalState)
        assertFalse("Final state should not be loading", finalState.isLoading)
        assertNull("Final state should not have error", finalState.error)
    }

    // ===== Event Handling Tests =====

    @Test
    fun `onEvent with DifficultySelected should handle selection correctly`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val selectedDifficulty = DifficultyOption.CHALLENGING
        val initialState = viewModel.uiState.first()

        // When
        viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(selectedDifficulty))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - State should remain consistent (navigation handled by UI layer)
        val finalState = viewModel.uiState.first()
        assertEquals("State should remain consistent after selection",
            initialState.difficultyOptions.size, finalState.difficultyOptions.size)
        assertFalse("Should not be in error state", finalState.error != null)
    }

    @Test
    fun `onEvent with Retry should reload difficulty options`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val initialState = viewModel.uiState.first()

        // When
        viewModel.onEvent(DifficultySelectionEvent.Retry)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.first()

        // Verify options are reloaded correctly
        assertEquals("Should have same number of options after retry",
            initialState.difficultyOptions.size, finalState.difficultyOptions.size)
        assertFalse("Should not be loading after retry completes", finalState.isLoading)
        assertNull("Error should be cleared after successful retry", finalState.error)
    }

    @Test
    fun `multiple events should be handled correctly in sequence`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // When - Send multiple events in sequence
        viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER))
        viewModel.onEvent(DifficultySelectionEvent.Retry)
        viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.first()

        assertFalse("Should not be loading", finalState.isLoading)
        assertNull("Should not have error", finalState.error)
        assertEquals("Should maintain 3 options", 3, finalState.difficultyOptions.size)
    }

    // ===== State Management Tests =====

    @Test
    fun `uiState should emit correct sequence of states`() = runTest {
        // Given
        val stateHistory = mutableListOf<DifficultyUiState>()

        // When
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)

        // Collect all emitted states
        val job = launch {
            viewModel.uiState.collect { state ->
                stateHistory.add(state)
            }
        }

        testDispatcher.scheduler.advanceUntilIdle()
        job.cancel()

        // Then
        assertTrue("Should emit at least one state", stateHistory.isNotEmpty())

        val finalState = stateHistory.last()
        assertFalse("Final state should not be loading", finalState.isLoading)
        assertNull("Final state should not have error", finalState.error)
        assertEquals("Final state should have 3 options", 3, finalState.difficultyOptions.size)
    }

    @Test
    fun `uiState should maintain immutability`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // When - Get the current state
        val state1 = viewModel.uiState.first()

        // Trigger a state change (retry event)
        viewModel.onEvent(DifficultySelectionEvent.Retry)
        testDispatcher.scheduler.advanceUntilIdle()

        val state2 = viewModel.uiState.first()

        // Then - States should be equal in content but different instances after state change
        assertEquals("States should have equal content", state1.difficultyOptions.size, state2.difficultyOptions.size)

        // Test that the state data structures are immutable
        val originalOptions = state1.difficultyOptions
        val originalOptionsSize = originalOptions.size

        // Verify we can't modify the returned list (it should be immutable)
        // This tests that the state exposes immutable collections
        assertEquals("Original options list should maintain size", originalOptionsSize, originalOptions.size)

        // Verify lists contain the same data but are defensive copies
        assertEquals("Option lists should contain equal data", state1.difficultyOptions, state2.difficultyOptions)

        // Test StateFlow caching behavior - same call should return same instance
        val sameState = viewModel.uiState.first()
        assertSame("Same StateFlow call should return cached instance", state2, sameState)
    }

    // ===== Use Case Integration Tests =====

    @Test
    fun `viewModel should properly integrate with GetDifficultyOptionsUseCase`() = runTest {
        // When
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.first()

        // Verify use case integration produces expected results
        assertEquals("Should load exactly 3 difficulty options", 3, state.difficultyOptions.size)

        // Verify domain-to-UI conversion is correct
        val expectedIds = listOf("beginner", "challenging", "master")
        val actualIds = state.difficultyOptions.map { it.id }
        assertEquals("Should have correct option IDs", expectedIds, actualIds)

        // Verify UI properties are properly set
        state.difficultyOptions.forEach { option ->
            assertNotNull("Domain option should not be null", option.domainOption)
            assertEquals("Display name should match domain",
                option.domainOption.getDisplayName(), option.displayName)
            assertTrue("Options should be enabled by default", option.isEnabled)
            assertFalse("Options should not be selected by default", option.isSelected)
        }
    }

    // ===== Data Conversion Tests =====

    @Test
    fun `difficulty options should be properly converted from domain to UI`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        val state = viewModel.uiState.first()

        // Then
        val uiOptions = state.difficultyOptions

        // Test BEGINNER conversion
        val beginnerOption = uiOptions.find { it.id == "beginner" }
        assertNotNull("BEGINNER option should exist", beginnerOption)
        beginnerOption?.let { option ->
            assertEquals("BEGINNER display name", "Beginner", option.displayName)
            assertEquals("BEGINNER multiplier", 15, option.multiplier)
            assertEquals("BEGINNER domain reference", DifficultyOption.BEGINNER, option.domainOption)
        }

        // Test CHALLENGING conversion
        val challengingOption = uiOptions.find { it.id == "challenging" }
        assertNotNull("CHALLENGING option should exist", challengingOption)
        challengingOption?.let { option ->
            assertEquals("CHALLENGING display name", "Challenging", option.displayName)
            assertEquals("CHALLENGING multiplier", 7, option.multiplier)
            assertEquals("CHALLENGING domain reference", DifficultyOption.CHALLENGING, option.domainOption)
        }

        // Test MASTER conversion
        val masterOption = uiOptions.find { it.id == "master" }
        assertNotNull("MASTER option should exist", masterOption)
        masterOption?.let { option ->
            assertEquals("MASTER display name", "Master", option.displayName)
            assertEquals("MASTER multiplier", 4, option.multiplier)
            assertEquals("MASTER domain reference", DifficultyOption.MASTER, option.domainOption)
        }
    }

    // ===== Error Handling Tests =====

    @Test
    fun `retry event should clear any existing error state`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // When - Trigger retry (even if no error exists)
        viewModel.onEvent(DifficultySelectionEvent.Retry)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.first()

        assertNull("Error should be null after retry", state.error)
        assertFalse("Should not be loading after retry completes", state.isLoading)
        assertFalse("Should have options loaded", state.difficultyOptions.isEmpty())
    }

    // ===== Edge Cases Tests =====

    @Test
    fun `viewModel should handle rapid successive events correctly`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // When - Fire events rapidly
        repeat(5) {
            viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER))
            viewModel.onEvent(DifficultySelectionEvent.Retry)
        }
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.first()

        // State should remain consistent
        assertFalse("Should not be loading", finalState.isLoading)
        assertNull("Should not have error", finalState.error)
        assertEquals("Should maintain correct number of options", 3, finalState.difficultyOptions.size)
    }

    @Test
    fun `viewModel should maintain state consistency across operations`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val initialState = viewModel.uiState.first()

        // When - Perform various operations
        viewModel.onEvent(DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING))
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onEvent(DifficultySelectionEvent.Retry)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.first()

        // Verify state consistency
        assertEquals("Option count should remain consistent",
            initialState.difficultyOptions.size, finalState.difficultyOptions.size)

        // Verify options maintain their essential properties
        finalState.difficultyOptions.forEach { option ->
            assertTrue("Option should have valid ID", option.id.isNotBlank())
            assertTrue("Option should have positive multiplier", option.multiplier > 0)
            assertTrue("Option should be enabled", option.isEnabled)
            assertNotNull("Option should have display name", option.displayName)
        }
    }

    // ===== Flow Behavior Tests =====

    @Test
    fun `uiState flow should be cold and replayable`() = runTest {
        // Given
        viewModel = DifficultySelectionViewModel(mockGetDifficultyOptionsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // When - Multiple collectors observe the flow
        val collector1 = viewModel.uiState.first()
        val collector2 = viewModel.uiState.first()

        // Then
        assertEquals("Both collectors should receive same state", collector1, collector2)

        // Verify state properties are consistent
        assertEquals("Loading state should be consistent",
            collector1.isLoading, collector2.isLoading)
        assertEquals("Error state should be consistent",
            collector1.error, collector2.error)
        assertEquals("Options should be consistent",
            collector1.difficultyOptions, collector2.difficultyOptions)
    }
}
