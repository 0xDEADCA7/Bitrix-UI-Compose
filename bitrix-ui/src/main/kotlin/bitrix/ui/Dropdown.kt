package bitrix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

/** Picks one of three or more options. Screen readers announce [label]. */
@Composable
fun Dropdown(options: List<String>, selected: Int, onSelect: (Int) -> Unit, label: String, modifier: Modifier = Modifier) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    var open by remember { mutableStateOf(false) }
    var width by remember { mutableIntStateOf(0) }
    val turn by animated(if (open) 1f else 0f, Bitrix.motion.toggle)
    val current = options.getOrElse(selected) { "" }
    Box(modifier.onSizeChanged { width = it.width }) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = ROW)
                .plate(source, t.surface, 15.dp)
                .clickable(source, null, role = Role.DropdownList) { open = true }
                .semantics {
                    contentDescription = label
                    stateDescription = current
                }
                .padding(start = 16.dp, end = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(current, Modifier.weight(1f).padding(end = Gap), weight = FontWeight.Medium)
            Canvas(Modifier.size(10.dp)) { chevron(t.ink, turn) }
        }
        if (open) {
            val density = LocalDensity.current
            Popup(remember(density) { Below(with(density) { 4.dp.roundToPx() }) }, { open = false }, PopupProperties(focusable = true)) {
                Options(options, selected, Modifier.width(with(density) { width.toDp() })) {
                    open = false
                    if (it != selected) onSelect(it)
                }
            }
        }
    }
}

@Composable
private fun Options(options: List<String>, selected: Int, modifier: Modifier, onSelect: (Int) -> Unit) {
    val t = Bitrix.tokens
    // The selected row is visible at once, even in a long list.
    val above = with(LocalDensity.current) { ROW.roundToPx() } * (selected - ROWS / 2)
    val scroll = rememberScrollState(above.coerceAtLeast(0))
    Column(
        modifier
            .background(t.border, RoundedCornerShape(17.dp))
            .padding(5.dp)
            .heightIn(max = ROW * ROWS)
            .verticalScroll(scroll),
    ) {
        options.forEachIndexed { index, option ->
            val source = remember { MutableInteractionSource() }
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = ROW)
                    .plate(source, if (index == selected) t.surface else t.border, 12.dp)
                    .selectable(index == selected, source, null, role = Role.RadioButton) { onSelect(index) }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(option, Modifier.weight(1f), weight = FontWeight.Medium)
                if (index == selected) Icon(Icon.Check, size = 16.dp)
            }
        }
    }
}

/** Puts the list under the button, or above it when there is no room below. */
private class Below(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val below = anchorBounds.bottom + gap
        val above = anchorBounds.top - gap - popupContentSize.height
        val fits = below + popupContentSize.height <= windowSize.height
        return IntOffset(anchorBounds.left, if (fits || above < 0) below else above)
    }
}

/** The desktop row is 37, which is hard to hit with a finger. */
private val ROW = 42.dp
private const val ROWS = 8
