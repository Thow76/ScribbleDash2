package com.example.scribbledash2.features.difficulty.state

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import org.junit.Test
import org.junit.Assert.*

class DifficultyOptionTest {

    // ===== Companion Object Tests =====

    @Test
    fun `BEGINNER companion object has correct values`() {
        // Given
        val beginner = DifficultyOption.BEGINNER

        // Then
        assertEquals("BEGINNER id should be 'beginner'", "beginner", beginner.id)
        assertEquals("BEGINNER multiplier should be 15", 15, beginner.multiplier)
        assertEquals("BEGINNER display name should be 'Beginner'", "Beginner", beginner.getDisplayName())
    }

    @Test
    fun `CHALLENGING companion object has correct values`() {
        // Given
        val challenging = DifficultyOption.CHALLENGING

        // Then
        assertEquals("CHALLENGING id should be 'challenging'", "challenging", challenging.id)
        assertEquals("CHALLENGING multiplier should be 7", 7, challenging.multiplier)
        assertEquals("CHALLENGING display name should be 'Challenging'", "Challenging", challenging.getDisplayName())
    }

    @Test
    fun `MASTER companion object has correct values`() {
        // Given
        val master = DifficultyOption.MASTER

        // Then
        assertEquals("MASTER id should be 'master'", "master", master.id)
        assertEquals("MASTER multiplier should be 4", 4, master.multiplier)
        assertEquals("MASTER display name should be 'Master'", "Master", master.getDisplayName())
    }

    @Test
    fun `difficulty multipliers are in descending order of difficulty`() {
        // Given
        val beginner = DifficultyOption.BEGINNER
        val challenging = DifficultyOption.CHALLENGING
        val master = DifficultyOption.MASTER

        // Then - Higher multiplier means easier (more forgiving path comparison)
        assertTrue("BEGINNER should have higher multiplier than CHALLENGING",
            beginner.multiplier > challenging.multiplier)
        assertTrue("CHALLENGING should have higher multiplier than MASTER",
            challenging.multiplier > master.multiplier)
    }

    // ===== getAllOptions() Tests =====

    @Test
    fun `getAllOptions returns all difficulty options in correct order`() {
        // When
        val options = DifficultyOption.getAllOptions()

        // Then
        assertEquals("Should have 3 options", 3, options.size)
        assertEquals("First should be BEGINNER", DifficultyOption.BEGINNER, options[0])
        assertEquals("Second should be CHALLENGING", DifficultyOption.CHALLENGING, options[1])
        assertEquals("Third should be MASTER", DifficultyOption.MASTER, options[2])
    }

    @Test
    fun `getAllOptions returns immutable list`() {
        // When
        val options1 = DifficultyOption.getAllOptions()
        val options2 = DifficultyOption.getAllOptions()

        // Then
        assertEquals("Should return same options", options1, options2)
        assertNotSame("Should return new list instance", options1, options2)
    }

    // ===== findById() Tests =====

    @Test
    fun `findById returns correct option for valid ids`() {
        // When & Then
        assertEquals("Should find BEGINNER", DifficultyOption.BEGINNER,
            DifficultyOption.findById("beginner"))
        assertEquals("Should find CHALLENGING", DifficultyOption.CHALLENGING,
            DifficultyOption.findById("challenging"))
        assertEquals("Should find MASTER", DifficultyOption.MASTER,
            DifficultyOption.findById("master"))
    }

    @Test
    fun `findById returns null for invalid id`() {
        // When & Then
        assertNull("Should return null for invalid id",
            DifficultyOption.findById("invalid"))
        assertNull("Should return null for empty string",
            DifficultyOption.findById(""))
        assertNull("Should return null for different case",
            DifficultyOption.findById("BEGINNER"))
    }

    // ===== calculateAdjustedStrokeWidth() Tests =====

    @Test
    fun `calculateAdjustedStrokeWidth applies multiplier correctly`() {
        // Given
        val userStrokeWidth = 2.0f

        // When & Then
        assertEquals("BEGINNER should apply multiplier 15", 30.0f,
            DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(userStrokeWidth), 0.01f)
        assertEquals("CHALLENGING should apply multiplier 7", 14.0f,
            DifficultyOption.CHALLENGING.calculateAdjustedStrokeWidth(userStrokeWidth), 0.01f)
        assertEquals("MASTER should apply multiplier 4", 8.0f,
            DifficultyOption.MASTER.calculateAdjustedStrokeWidth(userStrokeWidth), 0.01f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth handles edge cases`() {
        // When & Then
        assertEquals("Should handle zero stroke width", 0.0f,
            DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(0.0f), 0.01f)
        assertEquals("Should handle small stroke width", 0.15f,
            DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(0.01f), 0.01f)
        assertEquals("Should handle large stroke width", 150.0f,
            DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(10.0f), 0.01f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth returns correct multiplier for BEGINNER difficulty`() {
        // Given
        val userStrokeWidth = 2.0f

        // When
        val result = DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = userStrokeWidth * 15 // BEGINNER multiplier is 15
        assertEquals("BEGINNER difficulty should multiply by 15", expected, result, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth returns correct multiplier for CHALLENGING difficulty`() {
        // Given
        val userStrokeWidth = 3.0f

        // When
        val result = DifficultyOption.CHALLENGING.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = userStrokeWidth * 7 // CHALLENGING multiplier is 7
        assertEquals("CHALLENGING difficulty should multiply by 7", expected, result, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth returns correct multiplier for MASTER difficulty`() {
        // Given
        val userStrokeWidth = 4.0f

        // When
        val result = DifficultyOption.MASTER.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = userStrokeWidth * 4 // MASTER multiplier is 4
        assertEquals("MASTER difficulty should multiply by 4", expected, result, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth handles zero stroke width correctly`() {
        // Given
        val userStrokeWidth = 0.0f

        // When
        val result = DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        assertEquals("Zero stroke width should remain zero", 0.0f, result, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth handles very small positive values`() {
        // Given
        val userStrokeWidth = 0.001f

        // When
        val result = DifficultyOption.CHALLENGING.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = 0.001f * 7
        assertEquals("Very small values should be calculated correctly", expected, result, 0.0001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth handles large stroke width values`() {
        // Given
        val userStrokeWidth = 1000.0f

        // When
        val result = DifficultyOption.MASTER.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = 1000.0f * 4
        assertEquals("Large values should be calculated correctly", expected, result, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth handles decimal stroke width values`() {
        // Given
        val userStrokeWidth = 2.5f

        // When
        val result = DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = 2.5f * 15
        assertEquals("Decimal values should be calculated correctly", expected, result, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth maintains floating point precision`() {
        // Given
        val userStrokeWidth = 1.0f / 3.0f // Repeating decimal

        // When
        val result = DifficultyOption.CHALLENGING.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = (1.0f / 3.0f) * 7
        assertEquals("Floating point precision should be maintained", expected, result, 0.0001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth produces different results for different difficulties`() {
        // Given
        val userStrokeWidth = 5.0f

        // When
        val beginnerResult = DifficultyOption.BEGINNER.calculateAdjustedStrokeWidth(userStrokeWidth)
        val challengingResult = DifficultyOption.CHALLENGING.calculateAdjustedStrokeWidth(userStrokeWidth)
        val masterResult = DifficultyOption.MASTER.calculateAdjustedStrokeWidth(userStrokeWidth)

        // Then
        assertTrue("BEGINNER should produce larger stroke width than CHALLENGING",
            beginnerResult > challengingResult)
        assertTrue("CHALLENGING should produce larger stroke width than MASTER",
            challengingResult > masterResult)
        assertTrue("BEGINNER should produce largest stroke width",
            beginnerResult > masterResult)

        // Verify exact values
        assertEquals("BEGINNER result should be correct", 75.0f, beginnerResult, 0.001f)
        assertEquals("CHALLENGING result should be correct", 35.0f, challengingResult, 0.001f)
        assertEquals("MASTER result should be correct", 20.0f, masterResult, 0.001f)
    }

    @Test
    fun `calculateAdjustedStrokeWidth handles edge case of Float MAX_VALUE`() {
        // Given
        val userStrokeWidth = Float.MAX_VALUE / 10 // Avoid overflow

        // When
        val result = DifficultyOption.MASTER.calculateAdjustedStrokeWidth(userStrokeWidth) // Smallest multiplier

        // Then
        assertTrue("Should handle large values without overflow", result.isFinite())
        assertEquals("Should calculate correctly for large values",
            (Float.MAX_VALUE / 10) * 4, result, 0.001f)
    }

    // ===== getDisplayName() Tests =====

    @Test
    fun `getDisplayName returns proper capitalized names`() {
        // When & Then
        assertEquals("BEGINNER display name", "Beginner", DifficultyOption.BEGINNER.getDisplayName())
        assertEquals("CHALLENGING display name", "Challenging", DifficultyOption.CHALLENGING.getDisplayName())
        assertEquals("MASTER display name", "Master", DifficultyOption.MASTER.getDisplayName())
    }

    @Test
    fun `getDisplayName handles custom difficulty option`() {
        // Given
        val customOption = DifficultyOption("custom", 10)

        // When & Then
        assertEquals("Custom option should return capitalized id", "Custom", customOption.getDisplayName())
    }

    // ===== Comparison Methods Tests =====

    @Test
    fun `isEasierThan compares difficulty correctly`() {
        // When & Then
        assertTrue("BEGINNER should be easier than CHALLENGING",
            DifficultyOption.BEGINNER.isEasierThan(DifficultyOption.CHALLENGING))
        assertTrue("BEGINNER should be easier than MASTER",
            DifficultyOption.BEGINNER.isEasierThan(DifficultyOption.MASTER))
        assertTrue("CHALLENGING should be easier than MASTER",
            DifficultyOption.CHALLENGING.isEasierThan(DifficultyOption.MASTER))

        assertFalse("CHALLENGING should not be easier than BEGINNER",
            DifficultyOption.CHALLENGING.isEasierThan(DifficultyOption.BEGINNER))
        assertFalse("MASTER should not be easier than CHALLENGING",
            DifficultyOption.MASTER.isEasierThan(DifficultyOption.CHALLENGING))
        assertFalse("Option should not be easier than itself",
            DifficultyOption.BEGINNER.isEasierThan(DifficultyOption.BEGINNER))
    }

    @Test
    fun `isHarderThan compares difficulty correctly`() {
        // When & Then
        assertTrue("CHALLENGING should be harder than BEGINNER",
            DifficultyOption.CHALLENGING.isHarderThan(DifficultyOption.BEGINNER))
        assertTrue("MASTER should be harder than BEGINNER",
            DifficultyOption.MASTER.isHarderThan(DifficultyOption.BEGINNER))
        assertTrue("MASTER should be harder than CHALLENGING",
            DifficultyOption.MASTER.isHarderThan(DifficultyOption.CHALLENGING))

        assertFalse("BEGINNER should not be harder than CHALLENGING",
            DifficultyOption.BEGINNER.isHarderThan(DifficultyOption.CHALLENGING))
        assertFalse("CHALLENGING should not be harder than MASTER",
            DifficultyOption.CHALLENGING.isHarderThan(DifficultyOption.MASTER))
        assertFalse("Option should not be harder than itself",
            DifficultyOption.BEGINNER.isHarderThan(DifficultyOption.BEGINNER))
    }

    // ===== Navigation Methods Tests =====

    @Test
    fun `getNextHarder returns correct progression`() {
        // When & Then
        assertEquals("BEGINNER next harder should be CHALLENGING",
            DifficultyOption.CHALLENGING, DifficultyOption.BEGINNER.getNextHarder())
        assertEquals("CHALLENGING next harder should be MASTER",
            DifficultyOption.MASTER, DifficultyOption.CHALLENGING.getNextHarder())
        assertNull("MASTER next harder should be null (hardest)",
            DifficultyOption.MASTER.getNextHarder())
    }

    @Test
    fun `getNextEasier returns correct progression`() {
        // When & Then
        assertNull("BEGINNER next easier should be null (easiest)",
            DifficultyOption.BEGINNER.getNextEasier())
        assertEquals("CHALLENGING next easier should be BEGINNER",
            DifficultyOption.BEGINNER, DifficultyOption.CHALLENGING.getNextEasier())
        assertEquals("MASTER next easier should be CHALLENGING",
            DifficultyOption.CHALLENGING, DifficultyOption.MASTER.getNextEasier())
    }

    // ===== Business Logic Tests =====

    @Test
    fun `difficulty progression maintains consistent multiplier ratios`() {
        // Given
        val beginner = DifficultyOption.BEGINNER
        val challenging = DifficultyOption.CHALLENGING
        val master = DifficultyOption.MASTER

        // When
        val beginnerToChallengingRatio = beginner.multiplier.toFloat() / challenging.multiplier.toFloat()
        val challengingToMasterRatio = challenging.multiplier.toFloat() / master.multiplier.toFloat()

        // Then - Ratios should be reasonable (not too extreme)
        assertTrue("Beginner to Challenging ratio should be reasonable",
            beginnerToChallengingRatio >= 1.5f && beginnerToChallengingRatio <= 3.0f)
        assertTrue("Challenging to Master ratio should be reasonable",
            challengingToMasterRatio >= 1.5f && challengingToMasterRatio <= 3.0f)
    }

    @Test
    fun `all difficulty options have positive multipliers`() {
        // When
        val allOptions = DifficultyOption.getAllOptions()

        // Then
        allOptions.forEach { option ->
            assertTrue("${option.id} should have positive multiplier", option.multiplier > 0)
        }
    }

    @Test
    fun `all difficulty options have non-empty ids`() {
        // When
        val allOptions = DifficultyOption.getAllOptions()

        // Then
        allOptions.forEach { option ->
            assertFalse("${option.id} should have non-empty id", option.id.isBlank())
        }
    }

    @Test
    fun `custom difficulty option works correctly`() {
        // Given
        val customOption = DifficultyOption("expert", 2)

        // When & Then
        assertEquals("Custom option should have correct id", "expert", customOption.id)
        assertEquals("Custom option should have correct multiplier", 2, customOption.multiplier)
        assertEquals("Custom option should calculate stroke width", 4.0f,
            customOption.calculateAdjustedStrokeWidth(2.0f), 0.01f)
        assertEquals("Custom option should have display name", "Expert", customOption.getDisplayName())

        // Test comparisons with existing options
        assertTrue("Custom expert should be harder than master",
            customOption.isHarderThan(DifficultyOption.MASTER))
        assertFalse("Custom expert should not be easier than master",
            customOption.isEasierThan(DifficultyOption.MASTER))
    }
}
