package bitrix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A block of a screen. Components inside are one shade lighter, so they stand out on it.
 *
 * With [rows], the [Setting] rows touch each other and the upper and lower edges.
 */
@Composable
fun Card(modifier: Modifier = Modifier, rows: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val t = Bitrix.tokens
    Column(
        modifier
            .fillMaxWidth()
            .background(t.surface, RoundedCornerShape(28.dp))
            .padding(horizontal = PADDING, vertical = if (rows) 0.dp else PADDING),
        Arrangement.spacedBy(if (rows) 0.dp else t.gap),
    ) {
        BitrixTheme(t.copy(surface = t.border, border = mix(t.border, t.muted, LIFT))) { content() }
    }
}

/** A row of settings: a title with a note on the left, [control] on the right. */
@Composable
fun Setting(title: String, modifier: Modifier = Modifier, note: String = "", control: @Composable () -> Unit = {}) {
    val t = Bitrix.tokens
    Row(
        modifier.fillMaxWidth().heightIn(min = if (note.isEmpty()) 50.dp else 66.dp).padding(vertical = 5.dp),
        Arrangement.spacedBy(Gap),
        Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(title, weight = FontWeight.Medium)
            if (note.isNotEmpty()) Text(note, size = t.fontSize, color = t.muted, lines = 2)
        }
        control()
    }
}

private val PADDING = 24.dp
private const val LIFT = 0.2f
