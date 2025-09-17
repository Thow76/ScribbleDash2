package com.example.scribbledash2.di

import android.content.Context
import com.example.scribbledash2.features.common.data.datasource.CacheDataSource
import com.example.scribbledash2.features.common.domain.utils.SvgParser
import com.example.scribbledash2.features.difficulty.domain.usecase.GetDifficultyOptionsUseCase
import com.example.scribbledash2.features.drawscreen.domain.DrawingComparer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Single Hilt module that provides all application dependencies
 * Simplified approach suitable for ScribbleDash2's focused scope
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provides the difficulty options use case for business logic
     * Note: This use case has no dependencies, so @Inject constructor handles it
     * This provider is here for completeness and future dependency injection
     */
    @Provides
    @Singleton
    fun provideGetDifficultyOptionsUseCase(): GetDifficultyOptionsUseCase {
        return GetDifficultyOptionsUseCase()
    }

    /**
     * Provides the cache data source for managing cached resources
     */
    @Provides
    @Singleton
    fun provideCacheDataSource(): CacheDataSource {
        return CacheDataSource()
    }

    /**
     * Provides the SVG parser for parsing SVG files
     */
    @Provides
    @Singleton
    fun provideSvgParser(): SvgParser {
        return SvgParser()
    }

    /**
     * Provides the drawing comparer used to evaluate user drawings
     */
    @Provides
    @Singleton
    fun provideDrawingComparer(
        @ApplicationContext context: Context,
    ): DrawingComparer = DrawingComparer(context)
}
