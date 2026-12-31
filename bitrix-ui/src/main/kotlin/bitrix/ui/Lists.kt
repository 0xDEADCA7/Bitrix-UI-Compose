package bitrix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Строка списка, нажатие выбирает запись. [faded] приглушает ту, что ещё не готова. */
@Composable
fun ListItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    note: String = "",
    selected: Boolean = false,
    faded: Boolean = false,
    picture: (@Composable () -> Unit)? = null,
) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            // На компьютере строка 38, но в неё трудно попасть пальцем.
            .heightIn(min = 44.dp)
            .plate(source, if (selected) t.border else t.background, t.radius)
            .selectable(selected, source, null, role = Role.Button, onClick = onClick)
            .padding(horizontal = t.gap),
        Arrangement.spacedBy(t.gap),
        Alignment.CenterVertically,
    ) {
        if (picture != null) {
            Box(Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).alpha(if (faded) FADED else 1f)) { picture() }
        }
        Text(title, Modifier.weight(1f), t.fontSize, FontWeight.Medium, if (faded) t.muted else t.ink)
        if (note.isNotEmpty()) Text(note, size = t.fontSize, color = t.muted)
    }
}

/** Пустой список или поиск без результата. В [detail] напиши, что сделать дальше. */
@Composable
fun EmptyState(title: String, detail: String, modifier: Modifier = Modifier, icon: Icon = Icon.Folder) {
    val t = Bitrix.tokens
    Column(modifier.fillMaxWidth().heightIn(min = 152.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Box(Modifier.size(44.dp).background(t.surface, CircleShape), Alignment.Center) { Icon(icon, size = 23.dp, color = t.accent) }
        Text(title, Modifier.padding(top = 10.dp, bottom = 5.dp), 16.sp, FontWeight.SemiBold)
        Text(detail, size = 13.sp, color = t.muted, lines = 2, align = TextAlign.Center)
    }
}

private const val FADED = 0.45f
