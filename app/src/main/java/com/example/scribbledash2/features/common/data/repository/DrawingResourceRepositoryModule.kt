package com.example.scribbledash2.features.common.data.repository

import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DrawingResourceRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDrawingResourceRepository(
        impl: DrawingResourceRepositoryImpl
    ): DrawingResourceRepository
}

