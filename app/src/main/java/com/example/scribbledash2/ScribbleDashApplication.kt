package com.example.scribbledash2

import android.app.Application
import com.example.scribbledash2.features.common.domain.usecase.LoadSvgResourcesUseCase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ScribbleDashApplication @Inject constructor(
    private val loadSvgResourcesUseCase: LoadSvgResourcesUseCase,
) : Application() {
    // This class is used to initialize Hilt dependency injection framework
    // No additional setup is required here for now
}