package com.example.scribbledash2.features.common.domain.usecase

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Use case for loading SVG resources with business logic
 * Handles filtering, sorting, and validation of drawing resources
 */
class LoadSvgResourcesUseCase(
    private val repository: DrawingResourceRepository
) {

    /**
     * Load all available drawing resources
     * Resources are not filtered by difficulty - that's handled in the comparison algorithm
     */
    suspend fun loadAllResources(): Flow<List<DrawingResource>> {
        return repository.loadAllResources()
            .map { resources ->
                // Apply business logic: filter out invalid resources, sort by name
                resources
                    .filter { it.paths.isNotEmpty() && it.name.isNotBlank() }
                    .sortedBy { it.name }
            }
            .catch { exception ->
                // Handle errors gracefully
                throw ResourceLoadingException("Failed to load SVG resources", exception)
            }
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
