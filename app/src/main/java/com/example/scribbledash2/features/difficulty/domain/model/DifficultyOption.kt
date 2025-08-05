package com.example.scribbledash2.features.difficulty.domain.model

/**
 * Domain model representing a difficulty option for drawing challenges
 * Contains business logic and rules for difficulty-based scoring
 */
data class DifficultyOption(
    val id: String,
    val multiplier: Int // Multiplier for path comparison algorithm scoring
) {
    companion object {
        val BEGINNER = DifficultyOption(
            id = "beginner",
            multiplier = 15
        )

        val CHALLENGING = DifficultyOption(
            id = "challenging",
            multiplier = 7
        )

        val MASTER = DifficultyOption(
            id = "master",
            multiplier = 4
        )

        /**
         * Get all available difficulty options in order from easiest to hardest
         */
        fun getAllOptions(): List<DifficultyOption> = listOf(BEGINNER, CHALLENGING, MASTER)

        /**
         * Find difficulty option by ID
         */
        fun findById(id: String): DifficultyOption? = getAllOptions().find { it.id == id }
    }

    /**
     * Calculate adjusted stroke width for this difficulty level
     * Used in path comparison algorithm
     */
    fun calculateAdjustedStrokeWidth(userStrokeWidth: Float): Float {
        return userStrokeWidth * multiplier.toFloat()
    }

    /**
     * Get difficulty level name for display purposes
     * Maps domain concepts to user-friendly names
     */
    fun getDisplayName(): String = when (id) {
        "beginner" -> "Beginner"
        "challenging" -> "Challenging"
        "master" -> "Master"
        else -> id.replaceFirstChar { it.uppercase() }
    }

    /**
     * Check if this is an easier difficulty than another
     */
    fun isEasierThan(other: DifficultyOption): Boolean {
        return this.multiplier > other.multiplier
    }

    /**
     * Check if this is a harder difficulty than another
     */
    fun isHarderThan(other: DifficultyOption): Boolean {
        return this.multiplier < other.multiplier
    }

    /**
     * Get the next harder difficulty level
     */
    fun getNextHarder(): DifficultyOption? {
        val allOptions = getAllOptions()
        val currentIndex = allOptions.indexOf(this)
        return if (currentIndex < allOptions.size - 1) allOptions[currentIndex + 1] else null
    }

    /**
     * Get the next easier difficulty level
     */
    fun getNextEasier(): DifficultyOption? {
        val allOptions = getAllOptions()
        val currentIndex = allOptions.indexOf(this)
        return if (currentIndex > 0) allOptions[currentIndex - 1] else null
    }
}
