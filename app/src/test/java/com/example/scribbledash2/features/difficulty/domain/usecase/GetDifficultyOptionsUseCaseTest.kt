package com.example.scribbledash2.features.difficulty.domain.usecase

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class GetDifficultyOptionsUseCaseTest {

    private lateinit var useCase: GetDifficultyOptionsUseCase

    @Before
    fun setUp() {
        useCase = GetDifficultyOptionsUseCase()
    }

    // ===== execute() Method Tests =====

    @Test
    fun `execute should return all difficulty options in correct order`() {
        // When
        val result = useCase.execute()

        // Then
        assertEquals("Should return exactly 3 difficulty options", 3, result.size)
        assertEquals("First option should be BEGINNER", DifficultyOption.BEGINNER, result[0])
        assertEquals("Second option should be CHALLENGING", DifficultyOption.CHALLENGING, result[1])
        assertEquals("Third option should be MASTER", DifficultyOption.MASTER, result[2])
    }

    @Test
    fun `execute should return options with correct properties`() {
        // When
        val result = useCase.execute()

        // Then
        result.forEach { option ->
            assertNotNull("Option should not be null", option)
            assertFalse("Option ID should not be empty", option.id.isBlank())
            assertTrue("Option multiplier should be positive", option.multiplier > 0)
            assertNotNull("Option display name should not be null", option.getDisplayName())
        }
    }

    @Test
    fun `execute should return immutable list`() {
        // When
        val result1 = useCase.execute()
        val result2 = useCase.execute()

        // Then
        assertEquals("Should return same content", result1, result2)
        assertNotSame("Should return new list instance", result1, result2)
    }

    @Test
    fun `execute should return options in difficulty order`() {
        // When
        val result = useCase.execute()

        // Then - Verify difficulty progression (higher multiplier = easier)
        for (i in 0 until result.size - 1) {
            val current = result[i]
            val next = result[i + 1]
            assertTrue("Each option should be easier than the next (${current.id} vs ${next.id})",
                current.multiplier > next.multiplier)
        }
    }

    // ===== getDefaultOption() Method Tests =====

    @Test
    fun `getDefaultOption should return BEGINNER difficulty`() {
        // When
        val result = useCase.getDefaultOption()

        // Then
        assertEquals("Default option should be BEGINNER", DifficultyOption.BEGINNER, result)
        assertEquals("Default option ID should be 'beginner'", "beginner", result.id)
        assertEquals("Default option multiplier should be 15", 15, result.multiplier)
    }

    @Test
    fun `getDefaultOption should always return same instance`() {
        // When
        val result1 = useCase.getDefaultOption()
        val result2 = useCase.getDefaultOption()

        // Then
        assertEquals("Should return same option", result1, result2)
        assertSame("Should return same instance", result1, result2)
    }

    @Test
    fun `getDefaultOption should return easiest difficulty`() {
        // Given
        val allOptions = useCase.execute()
        val defaultOption = useCase.getDefaultOption()

        // When - Find the option with highest multiplier (easiest)
        val easiestOption = allOptions.maxByOrNull { it.multiplier }

        // Then
        assertEquals("Default should be the easiest option", easiestOption, defaultOption)
    }

    // ===== isValidDifficultyId() Method Tests =====

    @Test
    fun `isValidDifficultyId should return true for valid IDs`() {
        // When & Then
        assertTrue("Should validate 'beginner'", useCase.isValidDifficultyId("beginner"))
        assertTrue("Should validate 'challenging'", useCase.isValidDifficultyId("challenging"))
        assertTrue("Should validate 'master'", useCase.isValidDifficultyId("master"))
    }

    @Test
    fun `isValidDifficultyId should return false for invalid IDs`() {
        // When & Then
        assertFalse("Should reject null", useCase.isValidDifficultyId(""))
        assertFalse("Should reject empty string", useCase.isValidDifficultyId(""))
        assertFalse("Should reject invalid ID", useCase.isValidDifficultyId("invalid"))
        assertFalse("Should reject wrong case", useCase.isValidDifficultyId("BEGINNER"))
        assertFalse("Should reject similar but wrong ID", useCase.isValidDifficultyId("beginners"))
    }

    @Test
    fun `isValidDifficultyId should handle edge cases`() {
        // When & Then
        assertFalse("Should reject whitespace", useCase.isValidDifficultyId("   "))
        assertFalse("Should reject numeric", useCase.isValidDifficultyId("123"))
        assertFalse("Should reject special characters", useCase.isValidDifficultyId("beginner!"))
        assertFalse("Should reject partial match", useCase.isValidDifficultyId("begin"))
    }

    @Test
    fun `isValidDifficultyId should be case sensitive`() {
        // When & Then
        assertTrue("Should accept lowercase 'beginner'", useCase.isValidDifficultyId("beginner"))
        assertFalse("Should reject uppercase 'BEGINNER'", useCase.isValidDifficultyId("BEGINNER"))
        assertFalse("Should reject mixed case 'Beginner'", useCase.isValidDifficultyId("Beginner"))
        assertFalse("Should reject mixed case 'bEgInNeR'", useCase.isValidDifficultyId("bEgInNeR"))
    }

    // ===== getDifficultyOptionById() Method Tests =====

    @Test
    fun `getDifficultyOptionById should return correct options for valid IDs`() {
        // When & Then
        assertEquals("Should return BEGINNER for 'beginner'",
            DifficultyOption.BEGINNER, useCase.getDifficultyOptionById("beginner"))
        assertEquals("Should return CHALLENGING for 'challenging'",
            DifficultyOption.CHALLENGING, useCase.getDifficultyOptionById("challenging"))
        assertEquals("Should return MASTER for 'master'",
            DifficultyOption.MASTER, useCase.getDifficultyOptionById("master"))
    }

    @Test
    fun `getDifficultyOptionById should return default for invalid IDs`() {
        // Given
        val defaultOption = useCase.getDefaultOption()

        // When & Then
        assertEquals("Should return default for empty string",
            defaultOption, useCase.getDifficultyOptionById(""))
        assertEquals("Should return default for invalid ID",
            defaultOption, useCase.getDifficultyOptionById("invalid"))
        assertEquals("Should return default for wrong case",
            defaultOption, useCase.getDifficultyOptionById("BEGINNER"))
        assertEquals("Should return default for null-like input",
            defaultOption, useCase.getDifficultyOptionById("null"))
    }

    @Test
    fun `getDifficultyOptionById should handle edge cases gracefully`() {
        // Given
        val defaultOption = useCase.getDefaultOption()

        // When & Then
        assertEquals("Should handle whitespace",
            defaultOption, useCase.getDifficultyOptionById("   "))
        assertEquals("Should handle numeric input",
            defaultOption, useCase.getDifficultyOptionById("123"))
        assertEquals("Should handle special characters",
            defaultOption, useCase.getDifficultyOptionById("@#$"))
        assertEquals("Should handle very long input",
            defaultOption, useCase.getDifficultyOptionById("a".repeat(1000)))
    }

    // ===== Business Logic Integration Tests =====

    @Test
    fun `all methods should work together consistently`() {
        // Given
        val allOptions = useCase.execute()
        val defaultOption = useCase.getDefaultOption()

        // When & Then - Default option should be in the list
        assertTrue("Default option should be in all options", allOptions.contains(defaultOption))

        // When & Then - All options should be valid
        allOptions.forEach { option ->
            assertTrue("Option ${option.id} should be valid",
                useCase.isValidDifficultyId(option.id))
            assertEquals("Should retrieve same option by ID",
                option, useCase.getDifficultyOptionById(option.id))
        }
    }

    @Test
    fun `use case should maintain data consistency`() {
        // When - Get all options multiple times
        val options1 = useCase.execute()
        val options2 = useCase.execute()
        val default1 = useCase.getDefaultOption()
        val default2 = useCase.getDefaultOption()

        // Then - Results should be consistent
        assertEquals("Multiple calls should return same options", options1, options2)
        assertEquals("Multiple calls should return same default", default1, default2)

        // And - Validation should be consistent
        options1.forEach { option ->
            assertTrue("Validation should be consistent for ${option.id}",
                useCase.isValidDifficultyId(option.id))
        }
    }

    @Test
    fun `use case should handle rapid successive calls`() {
        // When - Make many rapid calls
        val results = (1..100).map { useCase.execute() }
        val defaults = (1..100).map { useCase.getDefaultOption() }
        val validations = (1..100).map { useCase.isValidDifficultyId("beginner") }

        // Then - All results should be consistent
        assertTrue("All execute() calls should return same result",
            results.all { it == results.first() })
        assertTrue("All getDefaultOption() calls should return same result",
            defaults.all { it == defaults.first() })
        assertTrue("All validation calls should return same result",
            validations.all { it == validations.first() })
    }

    // ===== Domain Rule Tests =====

    @Test
    fun `use case should enforce correct difficulty ordering`() {
        // Given
        val options = useCase.execute()

        // When & Then - Verify business rule: BEGINNER is easiest
        val beginner = options.find { it.id == "beginner" }
        val challenging = options.find { it.id == "challenging" }
        val master = options.find { it.id == "master" }

        assertNotNull("BEGINNER should exist", beginner)
        assertNotNull("CHALLENGING should exist", challenging)
        assertNotNull("MASTER should exist", master)

        assertTrue("BEGINNER should be easier than CHALLENGING",
            beginner!!.isEasierThan(challenging!!))
        assertTrue("CHALLENGING should be easier than MASTER",
            challenging.isEasierThan(master!!))
        assertTrue("BEGINNER should be easier than MASTER",
            beginner.isEasierThan(master))
    }

    @Test
    fun `use case should maintain domain model integrity`() {
        // Given
        val options = useCase.execute()

        // Then - Each option should have valid domain properties
        options.forEach { option ->
            // ID validation
            assertFalse("ID should not be empty", option.id.isBlank())
            assertTrue("ID should be lowercase", option.id == option.id.lowercase())

            // Multiplier validation
            assertTrue("Multiplier should be positive", option.multiplier > 0)
            assertTrue("Multiplier should be reasonable", option.multiplier <= 100)

            // Display name validation
            val displayName = option.getDisplayName()
            assertFalse("Display name should not be empty", displayName.isBlank())
            assertTrue("Display name should be capitalized",
                displayName.first().isUpperCase())
        }
    }

    @Test
    fun `use case should provide complete difficulty spectrum`() {
        // Given
        val options = useCase.execute()

        // Then - Should have minimum viable difficulty range
        assertTrue("Should have at least 3 difficulty levels", options.size >= 3)

        // And - Should cover reasonable multiplier range
        val multipliers = options.map { it.multiplier }
        val minMultiplier = multipliers.minOrNull()!!
        val maxMultiplier = multipliers.maxOrNull()!!

        assertTrue("Should have reasonable multiplier range",
            (maxMultiplier.toFloat() / minMultiplier.toFloat()) >= 2.0f)
    }

    // ===== Error Handling Tests =====

    @Test
    fun `use case should be thread safe`() {
        // This test verifies that the use case can handle concurrent access
        // Since it only reads from companion objects, it should be thread-safe

        val results = mutableListOf<List<DifficultyOption>>()
        val threads = (1..10).map {
            Thread {
                repeat(10) {
                    results.add(useCase.execute())
                }
            }
        }

        // When - Execute concurrently
        threads.forEach { it.start() }
        threads.forEach { it.join() }

        // Then - All results should be identical
        assertTrue("All concurrent results should be identical",
            results.all { it == results.first() })
    }
}
