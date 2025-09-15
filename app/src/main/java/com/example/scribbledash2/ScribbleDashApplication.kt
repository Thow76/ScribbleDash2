package com.example.scribbledash2

import android.app.Application
import com.example.scribbledash2.features.common.domain.usecase.LoadSvgResourcesUseCase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class ScribbleDashApplication @Inject constructor(
    private val loadSvgResourcesUseCase: LoadSvgResourcesUseCase,
) : Application() {
    override fun onCreate() {
        super.onCreate()

        CoroutineScope(Dispatchers.IO).launch {
            loadSvgResourcesUseCase.loadAllResources()
        }
    }
}
