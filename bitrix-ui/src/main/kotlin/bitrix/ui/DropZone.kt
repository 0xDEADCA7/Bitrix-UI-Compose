package bitrix.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** A place for files, a tap opens the file picker of the app. Use [note] to say what a tap does or what has been chosen. */
@Composable
fun DropZone(title: String, onClick: () -> Unit, modifier: Modifier = Modifier, note: String = "") {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = 108.dp)
            .plate(source, t.surface, 28.dp)
            .clickable(source, null, role = Role.Button, onClick = onClick)
            .padding(24.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Icon(Icon.Plus, Modifier.padding(bottom = t.gap), 23.dp)
        Text(title, weight = FontWeight.Medium, lines = 2, align = TextAlign.Center)
        if (note.isNotEmpty()) Text(note, Modifier.padding(top = 2.dp), t.fontSize, color = t.muted, lines = 3, align = TextAlign.Center)
    }
}
