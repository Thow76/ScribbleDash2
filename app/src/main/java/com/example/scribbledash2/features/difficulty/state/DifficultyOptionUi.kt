package com.example.scribbledash2.features.difficulty.state

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption

/**
 * UI representation of a difficulty option
 * Contains presentation-specific properties for display
 */
data class DifficultyOptionUi(
    val domainOption: DifficultyOption, // Reference to domain model
    val displayName: String,
    val isSelected: Boolean = false,
    val isEnabled: Boolean = true
) {
    companion object {
        /**
         * Convert domain model to UI model with display properties
         */
        fun fromDomain(
            domainOption: DifficultyOption,
            isSelected: Boolean = false,
            isEnabled: Boolean = true
        ): DifficultyOptionUi {
            return DifficultyOptionUi(
                domainOption = domainOption,
                displayName = domainOption.getDisplayName(),
                isSelected = isSelected,
                isEnabled = isEnabled
            )
        }

        /**
         * Convert list of domain options to UI options
         */
        fun fromDomainList(
            domainOptions: List<DifficultyOption>,
            selectedId: String? = null
        ): List<DifficultyOptionUi> {
            return domainOptions.map { option ->
                fromDomain(
                    domainOption = option,
                    isSelected = option.id == selectedId
                )
            }
        }
    }

    // Convenience properties for UI
    val id: String get() = domainOption.id
    val multiplier: Int get() = domainOption.multiplier
}
