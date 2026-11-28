package app.noctorium.launcher

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class PlayerHomeTest {

    @get:Rule
    val compose = createComposeRule()

    private class Music : PlayerHomeMusic {
        override val now = MutableStateFlow<PlayerHomeNow?>(
            PlayerHomeNow("Harbour Lights", "Night Tram", null, playing = false, positionMs = 60_000, durationMs = 240_000),
        )
        var presses = mutableListOf<String>()
        override fun playPause() { presses += "play" }
        override fun next() { presses += "next" }
        override fun previous() { presses += "previous" }
    }

    @Test
    fun `the clock, the battery and the progress read as a player shows them`() {
        val at = LocalDateTime.of(2026, 11, 28, 21, 5)
        assertEquals("21:05", clockText(at, twentyFourHour = true))
        assertEquals("9:05", clockText(at, twentyFourHour = false))
        assertEquals(57, batteryPercent(57, 100))
        assertNull(batteryPercent(-1, 100))
        assertEquals(0.25f, progressOf(PlayerHomeNow("", "", null, true, 60_000, 240_000)))
        assertEquals(0f, progressOf(PlayerHomeNow("", "", null, true, 60_000, 0)))
    }

    @Test
    fun `the buttons reach the player and Noctorium, and holding the clock offers the way out`() {
        val music = Music()
        val opened = mutableListOf<PlayerSection>()
        var left = false
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFB47CFF))) {
                PlayerHome(
                    music,
                    artwork = { _, modifier -> androidx.compose.foundation.layout.Box(modifier.background(Color(0xFF3A2A5A))) },
                    open = { opened += it },
                    leave = { left = true },
                )
            }
        }
        compose.onNodeWithText("Harbour Lights").assertExists()
        compose.onNodeWithContentDescription("Play").performClick()
        compose.onNodeWithContentDescription("Next").performClick()
        compose.onNodeWithContentDescription("Search").performClick()
        compose.onNodeWithContentDescription("Library").performClick()
        assertEquals(listOf("play", "next"), music.presses)
        assertEquals(listOf(PlayerSection.SEARCH, PlayerSection.LIBRARY), opened)

        // A picture of it, for looking at, when a folder is named: -Dnoctorium.screenshots=build/shots
        System.getProperty("noctorium.screenshots")?.let { folder ->
            File(folder).mkdirs()
            // The clock ticks for ever, so the picture is taken with time held still.
            compose.mainClock.autoAdvance = false
            compose.onRoot().captureRoboImage(File(folder, "player-home.png").path)
        }

        compose.mainClock.autoAdvance = true
        // The clock is at the top: holding it asks before leaving.
        compose.onRoot().performTouchInput { longClick(center.copy(y = 200f)) }
        compose.onNodeWithText("Leave").performClick()
        assertTrue(left)
    }
}
