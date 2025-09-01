package com.example.scribbledash2.features.common.domain.usecase

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Use case for loading SVG resources with business logic
 * Handles filtering, sorting, and validation of drawing resources
 */
@Singleton
class LoadSvgResourcesUseCase @Inject constructor(
    private val repository: DrawingResourceRepository
) {

    /**
     * Load all available drawing resources
     * Resources are not filtered by difficulty - that's handled in the comparison algorithm
     */
    suspend fun loadAllResources(): List<DrawingResource> {
        return repository.loadAllResources()
            .filter { it.paths.isNotEmpty() && it.name.isNotBlank() }
            .sortedBy { it.name }
    }

    /**
     * Get a random resource for the game
     */
    suspend fun getRandomResource(): DrawingResource? {
        return repository.getRandomResource()
    }
}

/**
 * Exception thrown when resource loading fails
 */
class ResourceLoadingException(message: String, cause: Throwable? = null) : Exception(message, cause)
