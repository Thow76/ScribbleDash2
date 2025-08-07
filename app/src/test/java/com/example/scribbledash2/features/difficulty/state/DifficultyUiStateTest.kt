package com.example.scribbledash2.features.difficulty.state

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import org.junit.Test
import org.junit.Assert.*

class DifficultyUiStateTest {

    // ===== Default Constructor Tests =====

    @Test
    fun `default constructor should create state with correct initial values`() {
        // When
        val uiState = DifficultyUiState()

        // Then
        assertFalse("Initial loading state should be false", uiState.isLoading)
        assertTrue("Initial difficulty options should be empty", uiState.difficultyOptions.isEmpty())
        assertNull("Initial error should be null", uiState.error)
    }

    @Test
    fun `constructor with parameters should set values correctly`() {
        // Given
        val isLoading = true
        val options = listOf(
            DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
            DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING)
        )
        val error = "Test error message"

        // When
        val uiState = DifficultyUiState(
            isLoading = isLoading,
            difficultyOptions = options,
            error = error
        )

        // Then
        assertEquals("Loading state should match", isLoading, uiState.isLoading)
        assertEquals("Difficulty options should match", options, uiState.difficultyOptions)
        assertEquals("Error should match", error, uiState.error)
    }

    // ===== State Combination Tests =====

    @Test
    fun `loading state with empty options and no error`() {
        // Given
        val uiState = DifficultyUiState(
            isLoading = true,
            difficultyOptions = emptyList(),
            error = null
        )

        // Then
        assertTrue("Should be loading", uiState.isLoading)
        assertTrue("Options should be empty during loading", uiState.difficultyOptions.isEmpty())
        assertNull("Error should be null during loading", uiState.error)
    }

    @Test
    fun `success state with loaded options and no error`() {
        // Given
        val options = listOf(
            DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
            DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING),
            DifficultyOptionUi.fromDomain(DifficultyOption.MASTER)
        )
        val uiState = DifficultyUiState(
            isLoading = false,
            difficultyOptions = options,
            error = null
        )

        // Then
        assertFalse("Should not be loading", uiState.isLoading)
        assertEquals("Should have 3 options", 3, uiState.difficultyOptions.size)
        assertNull("Error should be null on success", uiState.error)
    }

    @Test
    fun `error state with no loading and error message`() {
        // Given
        val errorMessage = "Failed to load difficulty options"
        val uiState = DifficultyUiState(
            isLoading = false,
            difficultyOptions = emptyList(),
            error = errorMessage
        )

        // Then
        assertFalse("Should not be loading", uiState.isLoading)
        assertTrue("Options should be empty on error", uiState.difficultyOptions.isEmpty())
        assertEquals("Error message should match", errorMessage, uiState.error)
    }

    // ===== Data Class Behavior Tests =====

    @Test
    fun `copy function should work correctly with no parameters`() {
        // Given
        val original = DifficultyUiState(
            isLoading = true,
            difficultyOptions = listOf(DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER)),
            error = "Original error"
        )

        // When
        val copied = original.copy()

        // Then
        assertEquals("Copied state should equal original", original, copied)
        assertNotSame("Copied state should be different instance", original, copied)
    }

    @Test
    fun `copy function should work correctly with parameter changes`() {
        // Given
        val original = DifficultyUiState(
            isLoading = true,
            difficultyOptions = emptyList(),
            error = "Original error"
        )

        // When
        val modifiedLoading = original.copy(isLoading = false)
        val modifiedOptions = original.copy(
            difficultyOptions = listOf(DifficultyOptionUi.fromDomain(DifficultyOption.MASTER))
        )
        val modifiedError = original.copy(error = "New error")

        // Then
        assertFalse("Modified loading state should be false", modifiedLoading.isLoading)
        assertEquals("Original error should be preserved", original.error, modifiedLoading.error)

        assertEquals("Modified options should have 1 item", 1, modifiedOptions.difficultyOptions.size)
        assertTrue("Original loading state should be preserved", modifiedOptions.isLoading)

        assertEquals("Modified error should be updated", "New error", modifiedError.error)
        assertTrue("Original loading state should be preserved", modifiedError.isLoading)
    }

    @Test
    fun `equals and hashCode should work correctly`() {
        // Given
        val options = listOf(DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING))
        val state1 = DifficultyUiState(isLoading = false, difficultyOptions = options, error = null)
        val state2 = DifficultyUiState(isLoading = false, difficultyOptions = options, error = null)
        val state3 = DifficultyUiState(isLoading = true, difficultyOptions = options, error = null)

        // Then
        assertEquals("Equal states should be equal", state1, state2)
        assertEquals("Equal states should have same hashCode", state1.hashCode(), state2.hashCode())
        assertNotEquals("Different states should not be equal", state1, state3)
        assertNotEquals("Different states should have different hashCode",
            state1.hashCode(), state3.hashCode())
    }

    // ===== State Validation Tests =====

    @Test
    fun `state should handle null error correctly`() {
        // Given
        val uiState = DifficultyUiState(error = null)

        // Then
        assertNull("Error should be null", uiState.error)
        assertFalse("Should not be in error state when error is null", uiState.error != null)
    }

    @Test
    fun `state should handle empty error string correctly`() {
        // Given
        val uiState = DifficultyUiState(error = "")

        // Then
        assertEquals("Error should be empty string", "", uiState.error)
        assertTrue("Should be in error state even with empty string", uiState.error != null)
    }

    @Test
    fun `state should handle empty options list correctly`() {
        // Given
        val uiState = DifficultyUiState(difficultyOptions = emptyList())

        // Then
        assertTrue("Options should be empty", uiState.difficultyOptions.isEmpty())
        assertEquals("Options size should be 0", 0, uiState.difficultyOptions.size)
    }

    @Test
    fun `state should handle large options list correctly`() {
        // Given
        val manyOptions = (1..10).map { index ->
            DifficultyOptionUi.fromDomain(DifficultyOption("option_$index", index))
        }
        val uiState = DifficultyUiState(difficultyOptions = manyOptions)

        // Then
        assertFalse("Options should not be empty", uiState.difficultyOptions.isEmpty())
        assertEquals("Options size should be 10", 10, uiState.difficultyOptions.size)
    }

    // ===== Option List Validation Tests =====

    @Test
    fun `state should preserve option order`() {
        // Given
        val expectedOrder = listOf(
            DifficultyOptionUi.fromDomain(DifficultyOption.MASTER),
            DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
            DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING)
        )
        val uiState = DifficultyUiState(difficultyOptions = expectedOrder)

        // Then
        assertEquals("Options should maintain order", expectedOrder, uiState.difficultyOptions)
        assertEquals("First option should be MASTER", "master", uiState.difficultyOptions[0].id)
        assertEquals("Second option should be BEGINNER", "beginner", uiState.difficultyOptions[1].id)
        assertEquals("Third option should be CHALLENGING", "challenging", uiState.difficultyOptions[2].id)
    }

    @Test
    fun `state should handle duplicate options`() {
        // Given
        val duplicateOptions = listOf(
            DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
            DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER),
            DifficultyOptionUi.fromDomain(DifficultyOption.CHALLENGING)
        )
        val uiState = DifficultyUiState(difficultyOptions = duplicateOptions)

        // Then
        assertEquals("Should preserve all options including duplicates", 3, uiState.difficultyOptions.size)
        assertEquals("First option should be BEGINNER", "beginner", uiState.difficultyOptions[0].id)
        assertEquals("Second option should also be BEGINNER", "beginner", uiState.difficultyOptions[1].id)
        assertEquals("Third option should be CHALLENGING", "challenging", uiState.difficultyOptions[2].id)
    }

    // ===== Integration with DifficultyOptionUi Tests =====

    @Test
    fun `state should work correctly with DifficultyOptionUi fromDomain conversion`() {
        // Given
        val domainOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )
        val uiOptions = domainOptions.map { DifficultyOptionUi.fromDomain(it) }
        val uiState = DifficultyUiState(difficultyOptions = uiOptions)

        // Then
        assertEquals("Should have same number of options", domainOptions.size, uiState.difficultyOptions.size)

        uiState.difficultyOptions.forEachIndexed { index, uiOption ->
            val domainOption = domainOptions[index]
            assertEquals("ID should match", domainOption.id, uiOption.id)
            assertEquals("Display name should match", domainOption.getDisplayName(), uiOption.displayName)
            assertEquals("Multiplier should match", domainOption.multiplier, uiOption.multiplier)
            assertFalse("Should not be selected by default", uiOption.isSelected)
            assertTrue("Should be enabled by default", uiOption.isEnabled)
        }
    }

    @Test
    fun `state should work correctly with DifficultyOptionUi fromDomainList conversion`() {
        // Given
        val domainOptions = DifficultyOption.getAllOptions()
        val uiOptions = DifficultyOptionUi.fromDomainList(domainOptions, selectedId = "challenging")
        val uiState = DifficultyUiState(difficultyOptions = uiOptions)

        // Then
        assertEquals("Should have 3 options", 3, uiState.difficultyOptions.size)

        val challengingOption = uiState.difficultyOptions.find { it.id == "challenging" }
        assertNotNull("Challenging option should exist", challengingOption)
        assertTrue("Challenging option should be selected", challengingOption?.isSelected == true)

        val otherOptions = uiState.difficultyOptions.filter { it.id != "challenging" }
        otherOptions.forEach { option ->
            assertFalse("Other options should not be selected", option.isSelected)
        }
    }

    // ===== State Transition Tests =====

    @Test
    fun `should represent typical loading to success state transition`() {
        // Given - Initial loading state
        val loadingState = DifficultyUiState(
            isLoading = true,
            difficultyOptions = emptyList(),
            error = null
        )

        // When - Transition to success state
        val successState = loadingState.copy(
            isLoading = false,
            difficultyOptions = DifficultyOptionUi.fromDomainList(DifficultyOption.getAllOptions())
        )

        // Then
        assertTrue("Initial state should be loading", loadingState.isLoading)
        assertTrue("Initial state should have no options", loadingState.difficultyOptions.isEmpty())

        assertFalse("Success state should not be loading", successState.isLoading)
        assertEquals("Success state should have 3 options", 3, successState.difficultyOptions.size)
        assertNull("Success state should have no error", successState.error)
    }

    @Test
    fun `should represent typical loading to error state transition`() {
        // Given - Initial loading state
        val loadingState = DifficultyUiState(
            isLoading = true,
            difficultyOptions = emptyList(),
            error = null
        )

        // When - Transition to error state
        val errorMessage = "Network error occurred"
        val errorState = loadingState.copy(
            isLoading = false,
            error = errorMessage
        )

        // Then
        assertTrue("Initial state should be loading", loadingState.isLoading)
        assertNull("Initial state should have no error", loadingState.error)

        assertFalse("Error state should not be loading", errorState.isLoading)
        assertEquals("Error state should have error message", errorMessage, errorState.error)
        assertTrue("Error state should still have empty options", errorState.difficultyOptions.isEmpty())
    }

    @Test
    fun `should represent error to retry loading state transition`() {
        // Given - Initial error state
        val errorState = DifficultyUiState(
            isLoading = false,
            difficultyOptions = emptyList(),
            error = "Previous error"
        )

        // When - Transition to retry loading state
        val retryState = errorState.copy(
            isLoading = true,
            error = null
        )

        // Then
        assertFalse("Initial state should not be loading", errorState.isLoading)
        assertNotNull("Initial state should have error", errorState.error)

        assertTrue("Retry state should be loading", retryState.isLoading)
        assertNull("Retry state should clear error", retryState.error)
        assertTrue("Retry state should maintain empty options", retryState.difficultyOptions.isEmpty())
    }

    // ===== toString() Method Tests =====

    @Test
    fun `toString should provide meaningful representation`() {
        // Given
        val uiState = DifficultyUiState(
            isLoading = false,
            difficultyOptions = listOf(DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER)),
            error = null
        )

        // When
        val stringRepresentation = uiState.toString()

        // Then
        assertNotNull("toString should not return null", stringRepresentation)
        assertTrue("toString should contain class name",
            stringRepresentation.contains("DifficultyUiState"))
        assertTrue("toString should contain isLoading info",
            stringRepresentation.contains("isLoading"))
        assertTrue("toString should contain difficultyOptions info",
            stringRepresentation.contains("difficultyOptions"))
        assertTrue("toString should contain error info",
            stringRepresentation.contains("error"))
    }
}
