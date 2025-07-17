package com.example.scribbledash2.features.difficulty.state

import org.junit.Test
import org.junit.Assert.*

class DifficultyOptionTest {

    @Test
    fun `BEGINNER companion object has correct values`() {
        // Given
        val beginner = DifficultyOption.BEGINNER

        // Then
        assertEquals("BEGINNER id should be 'beginner'", "beginner", beginner.id)
        assertEquals("BEGINNER name should be 'Beginner'", "Beginner", beginner.name)
        assertEquals("BEGINNER multiplier should be 15", 15, beginner.multiplier)
    }

    @Test
    fun `CHALLENGING companion object has correct values`() {
        // Given
        val challenging = DifficultyOption.CHALLENGING

        // Then
        assertEquals("CHALLENGING id should be 'challenging'", "challenging", challenging.id)
        assertEquals("CHALLENGING name should be 'Challenging'", "Challenging", challenging.name)
        assertEquals("CHALLENGING multiplier should be 7", 7, challenging.multiplier)
    }

    @Test
    fun `MASTER companion object has correct values`() {
        // Given
        val master = DifficultyOption.MASTER

        // Then
        assertEquals("MASTER id should be 'master'", "master", master.id)
        assertEquals("MASTER name should be 'Master'", "Master", master.name)
        assertEquals("MASTER multiplier should be 4", 4, master.multiplier)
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
        assertTrue("BEGINNER should have highest multiplier",
            beginner.multiplier > master.multiplier)
    }

    @Test
    fun `all companion objects have unique ids`() {
        // Given
        val allOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When
        val uniqueIds = allOptions.map { it.id }.toSet()

        // Then
        assertEquals("All difficulty options should have unique ids",
            allOptions.size, uniqueIds.size)
    }

    @Test
    fun `all companion objects have unique names`() {
        // Given
        val allOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When
        val uniqueNames = allOptions.map { it.name }.toSet()

        // Then
        assertEquals("All difficulty options should have unique names",
            allOptions.size, uniqueNames.size)
    }

    @Test
    fun `all companion objects have unique multipliers`() {
        // Given
        val allOptions = listOf(
            DifficultyOption.BEGINNER,
            DifficultyOption.CHALLENGING,
            DifficultyOption.MASTER
        )

        // When
        val uniqueMultipliers = allOptions.map { it.multiplier }.toSet()

        // Then
        assertEquals("All difficulty options should have unique multipliers",
            allOptions.size, uniqueMultipliers.size)
    }

    @Test
    fun `DifficultyOption equality works correctly`() {
        // Given
        val option1 = DifficultyOption("test", "Test", 10)
        val option2 = DifficultyOption("test", "Test", 10)
        val option3 = DifficultyOption("test", "Test", 5)

        // Then
        assertEquals("Identical options should be equal", option1, option2)
        assertEquals("Identical options should have same hashCode", option1.hashCode(), option2.hashCode())
        assertNotEquals("Options with different multipliers should not be equal", option1, option3)
    }

    @Test
    fun `companion objects are consistent across multiple access`() {
        // Given & When
        val beginner1 = DifficultyOption.BEGINNER
        val beginner2 = DifficultyOption.BEGINNER

        // Then
        assertSame("BEGINNER companion object should be the same instance", beginner1, beginner2)
        assertEquals("BEGINNER companion object should be equal", beginner1, beginner2)
    }
}
