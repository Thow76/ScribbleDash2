package com.example.scribbledash2.resources

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.scribbledash2.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies that all critical string resources match their expected values.
 */
@RunWith(AndroidJUnit4::class)
class StringResourcesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun homeTitle_isCorrect() {
        val expected = "Scribble Dash"
        val actual = context.getString(R.string.home_title)
        assertEquals("home_title should match", expected, actual)
    }

    @Test
    fun statisticsLabel_isCorrect() {
        val expected = "Statistics"
        val actual = context.getString(R.string.statistics)
        assertEquals("statistics should match", expected, actual)
    }

    @Test
    fun homeLabel_isCorrect() {
        val expected = "Home"
        val actual = context.getString(R.string.home)
        assertEquals("home should match", expected, actual)
    }

    @Test
    fun gameModeName_isCorrect() {
        val expected = "One Round Wonder"
        val actual = context.getString(R.string.game_mode_one_round_wonder_name)
        assertEquals("game_mode_one_round_wonder_name should match", expected, actual)
    }

    @Test
    fun gameModeDescription_isCorrect() {
        val expected = "Quick, single round drawing"
        val actual = context.getString(R.string.game_mode_one_round_wonder_description)
        assertEquals("game_mode_one_round_wonder_description should match", expected, actual)
    }

    @Test
    fun startDrawingText_isCorrect() {
        val expected = "Start drawing!"
        val actual = context.getString(R.string.start_drawing)
        assertEquals("start_drawing should match", expected, actual)
    }

    @Test
    fun selectGameModeText_isCorrect() {
        val expected = "Select game mode"
        val actual = context.getString(R.string.select_game_mode)
        assertEquals("select_game_mode should match", expected, actual)
    }
}
