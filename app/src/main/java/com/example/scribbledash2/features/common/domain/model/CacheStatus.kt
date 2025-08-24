package com.example.scribbledash2.features.common.domain.model

/**
 * Simple cache status for SVG resource loading
 * Matches the basic requirement: "Cache loaded resources (skip reload if already done)"
 */
sealed interface CacheStatus {
    object NotLoaded : CacheStatus
    object Loading : CacheStatus
    data class Loaded(val resourceCount: Int) : CacheStatus
    data class Failed(val error: String) : CacheStatus
}
