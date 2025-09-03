package com.example.scribbledash2.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationRootTest {
    @Test
    fun createRoute_replacesParameterWithValue() {
        val route = Screen.Draw.createRoute("expert")
        assertEquals("draw/expert", route)
    }
}
