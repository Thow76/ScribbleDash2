package com.example.scribbledash2.features.difficulty.state

import org.junit.Test
import org.junit.Assert.*

class DifficultyUiStateTest {

    @Test
    fun `default state has correct initial values`() {
        // Given
        val state = DifficultyUiState()

        // Then
        assertFalse("isLoading should be false by default", state.isLoading)
        assertTrue("difficultyOptions should be empty by default", state.difficultyOptions.isEmpty())
        assertNull("error should be null by default", state.error)
    }

    @Test
    fun `copy with isLoading true updates only isLoading`() {
        // Given
        val originalState = DifficultyUiState()

        // When
        val updatedState = originalState.copy(isLoading = true)

        // Then
        assertTrue("isLoading should be true", updatedState.isLoading)
        assertTrue("difficultyOptions should remain empty", updatedState.difficultyOptions.isEmpty())
        assertNull("error should remain null", updatedState.error)
    }

    @Test
    fun `copy with difficultyOptions updates only difficultyOptions`() {
        // Given
        val originalState = DifficultyUiState()
        val options = listOf(DifficultyOption.BEGINNER, DifficultyOption.CHALLENGING)

        // When
        val updatedState = originalState.copy(difficultyOptions = options)

        // Then
        assertFalse("isLoading should remain false", updatedState.isLoading)
        assertEquals("difficultyOptions should be updated", options, updatedState.difficultyOptions)
        assertNull("error should remain null", updatedState.error)
    }

    @Test
    fun `copy with error updates only error`() {
        // Given
        val originalState = DifficultyUiState()
        val errorMessage = "Failed to load difficulty options"

        // When
        val updatedState = originalState.copy(error = errorMessage)

        // Then
        assertFalse("isLoading should remain false", updatedState.isLoading)
        assertTrue("difficultyOptions should remain empty", updatedState.difficultyOptions.isEmpty())
        assertEquals("error should be updated", errorMessage, updatedState.error)
    }

    @Test
    fun `copy with all parameters updates all fields`() {
        // Given
        val originalState = DifficultyUiState()
        val options = listOf(DifficultyOption.MASTER)
        val errorMessage = "Network error"

        // When
        val updatedState = originalState.copy(
            isLoading = true,
            difficultyOptions = options,
            error = errorMessage
        )

        // Then
        assertTrue("isLoading should be true", updatedState.isLoading)
        assertEquals("difficultyOptions should be updated", options, updatedState.difficultyOptions)
        assertEquals("error should be updated", errorMessage, updatedState.error)
    }

    @Test
    fun `equality works correctly for identical states`() {
        // Given
        val options = listOf(DifficultyOption.BEGINNER)
        val state1 = DifficultyUiState(
            isLoading = true,
            difficultyOptions = options,
            error = "test error"
        )
        val state2 = DifficultyUiState(
            isLoading = true,
            difficultyOptions = options,
            error = "test error"
        )

        // Then
        assertEquals("Identical states should be equal", state1, state2)
        assertEquals("Identical states should have same hashCode", state1.hashCode(), state2.hashCode())
    }

    @Test
    fun `equality works correctly for different states`() {
        // Given
        val state1 = DifficultyUiState(isLoading = true)
        val state2 = DifficultyUiState(isLoading = false)

        // Then
        assertNotEquals("Different states should not be equal", state1, state2)
    }
}
