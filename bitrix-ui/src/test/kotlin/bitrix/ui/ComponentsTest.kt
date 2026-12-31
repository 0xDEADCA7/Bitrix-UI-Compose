package bitrix.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
class ComponentsTest {
    @Test
    fun `plain tabs and drop zone react to a tap`() {
        var page by mutableIntStateOf(0)
        var taps = 0
        show {
            Column {
                Tabs(listOf(Tab("One"), Tab("Two")), page, { page = it }, variant = TabVariant.Plain)
                DropZone("Files", { taps++ }, note = "Tap")
            }
        }
        compose.onNodeWithText("Two").performClick().assertIsSelected()
        compose.onNodeWithText("Files").performClick()
        assertEquals(1, taps)
    }

    @get:Rule val compose = createComposeRule()

    private fun show(content: @Composable () -> Unit) = compose.setContent { BitrixTheme(content = content) }

    @Test
    fun `button off does not react`() {
        var clicks = 0
        show {
            Column {
                Button("Yes", { clicks++ })
                Button("No", { clicks += 100 }, kind = Kind.Off)
            }
        }
        compose.onNodeWithText("Yes").performClick()
        compose.onNodeWithText("No").assertIsNotEnabled().performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun `switch turns on`() {
        var on by mutableStateOf(false)
        show { Switch(on, { on = it }, "Sound") }
        compose.onNodeWithContentDescription("Sound").performClick().assertIsOn()
    }

    @Test
    fun `disabled tab stays unselected`() {
        var selected by mutableIntStateOf(0)
        show { Tabs(listOf(Tab("File"), Tab("Link"), Tab("Archive", enabled = false)), selected, { selected = it }) }
        compose.onNodeWithText("Link").performClick().assertIsSelected()
        compose.onNodeWithText("Archive").performClick()
        assertEquals(1, selected)
    }

    @Test
    fun `dropdown selects and closes`() {
        var selected by mutableIntStateOf(0)
        show { Dropdown(listOf("Русский", "English", "Deutsch"), selected, { selected = it }, "Language", Modifier.width(200.dp)) }
        compose.onNodeWithContentDescription("Language").performClick()
        compose.onNodeWithText("Deutsch").performClick()
        assertEquals(2, selected)
        compose.onNodeWithText("English").assertDoesNotExist()
    }

    @Test
    fun `search clears its text`() {
        val state = TextFieldState()
        show { Search(state, "Search", "Clear") }
        compose.onNodeWithContentDescription("Clear").assertDoesNotExist()
        compose.onNodeWithContentDescription("Search").performTextInput("dubbing")
        compose.onNodeWithContentDescription("Clear").performClick()
        assertEquals("", state.text.toString())
    }

    @Test
    fun `slider follows the finger and reports the release once`() {
        var value by mutableFloatStateOf(0f)
        var releases = 0
        show { Slider(value, { value = it }, "Volume", Modifier.width(224.dp), onRelease = { releases++ }) }
        val slider = compose.onNodeWithContentDescription("Volume")
        slider.performTouchInput { swipe(center.copy(x = 12f), center.copy(x = 162f), 300) }
        assertEquals(0.75f, value, 0.01f)
        assertEquals(1, releases)
        slider.performTouchInput { down(center); up() }
        assertEquals(0.5f, value, 0.01f)
        slider.performSemanticsAction(SemanticsActions.SetProgress) { check(it(0.2f)) }
        assertEquals(0.2f, value, 0.01f)
    }

    @Test
    fun `scrolling over a slider does not change it`() {
        val scroll = ScrollState(0)
        var value by mutableFloatStateOf(0.5f)
        show {
            Column(Modifier.verticalScroll(scroll)) {
                Spacer(Modifier.height(400.dp))
                Slider(value, { value = it }, "Volume", Modifier.width(224.dp))
                Spacer(Modifier.height(900.dp))
            }
        }
        compose.onNodeWithContentDescription("Volume").performTouchInput { swipe(center.copy(x = 20f), center.copy(x = 24f, y = -200f), 300) }
        compose.waitForIdle()
        assertEquals(0.5f, value)
        assertTrue(scroll.value > 0)
    }

    @Test
    fun `toasts leave and let the next ones in`() {
        val toasts = Toasts()
        show {
            Column {
                Button("Notify", { repeat(4) { toasts.push("Message $it", 2000) } })
                ToastStack(toasts)
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Notify").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Message 2").assertExists()
        compose.onNodeWithText("Message 3").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(2000)
        compose.onNodeWithText("Message 0").assertDoesNotExist()
        compose.onNodeWithText("Message 3").assertExists()
        compose.mainClock.advanceTimeBy(2500)
        assertTrue(toasts.notices.isEmpty())
    }

    @Test
    fun `list rows are tall enough for a finger`() {
        show { ListItem("Record", {}) }
        compose.onNodeWithText("Record").assertHeightIsAtLeast(44.dp)
    }
}
