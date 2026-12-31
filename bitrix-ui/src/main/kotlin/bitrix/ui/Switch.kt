package bitrix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Включает и выключает настройку сразу. [label] читает экранный диктор. */
@Composable
fun Switch(on: Boolean, onChange: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val part by animated(if (on) 1f else 0f, Bitrix.motion.toggle)
    Canvas(
        modifier
            .size(44.dp, 28.dp)
            .ring(focused, 10.dp)
            .toggleable(on, source, null, role = Role.Switch, onValueChange = onChange)
            .semantics { contentDescription = label },
    ) {
        fromStart {
            val inset = 4.dp.toPx()
            val knob = size.height - 2 * inset
            drawRoundRect(mix(t.border, t.accent, part), cornerRadius = CornerRadius(10.dp.toPx()))
            drawRoundRect(
                mix(t.muted, t.background, part),
                Offset(inset + (size.width - size.height) * part, inset),
                Size(knob, knob),
                CornerRadius(7.dp.toPx()),
            )
        }
    }
}
