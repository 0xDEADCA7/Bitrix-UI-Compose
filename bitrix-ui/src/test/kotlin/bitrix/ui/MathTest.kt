package bitrix.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class MathTest {
    @Test
    fun `initials keep emoji whole`() {
        assertEquals("AL", initials("Ada King Lovelace"))
        assertEquals("🎙", initials("🎙"))
        assertEquals("?", initials("  "))
    }

    @Test
    fun `colors mix like in egui`() {
        assertEquals(Color(0xFF262626), mix(Color(0xFF161616), Color(0xFF363636), 0.5f))
    }

    @Test
    fun `broken numbers do not break a component`() {
        assertEquals(0f, fraction(Float.NaN))
        assertEquals(1f, fraction(Float.POSITIVE_INFINITY))
        assertEquals("an empty range", 0f, partOf(5f, 5f..5f))
    }

    @Test
    fun `slider goes by steps and reaches the end`() {
        assertEquals(30f, valueAt(0.31f, 0f..100f, 10f))
        assertEquals(1.5f, valueAt(0.25f, 1f..3f, 0f))
        assertEquals("the last step is shorter", 100f, valueAt(1f, 0f..100f, 30f))
    }
}
