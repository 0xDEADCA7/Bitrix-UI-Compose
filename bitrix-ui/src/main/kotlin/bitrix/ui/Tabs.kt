package bitrix.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Immutable
data class Tab(val label: String, val count: Int? = null, val enabled: Boolean = true)

enum class TabVariant {
    Segmented,
    Underline,

    /** Only words, for the header of an app. */
    Plain,
}

/** Switches between 2 to 5 sections of one screen. */
@Composable
fun Tabs(tabs: List<Tab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, variant: TabVariant = TabVariant.Segmented) =
    if (variant == TabVariant.Plain) {
        PlainTabs(tabs, selected, onSelect, modifier)
    } else {
        Segments(tabs, selected, onSelect, modifier.fillMaxWidth(), variant, Role.Tab)
    }

@Composable
private fun PlainTabs(tabs: List<Tab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val t = Bitrix.tokens
    // Words are 20 apart, 16 of it belongs to the touch areas.
    Row(modifier.selectableGroup(), Arrangement.spacedBy(4.dp)) {
        tabs.forEachIndexed { index, tab ->
            val source = remember { MutableInteractionSource() }
            val focused by source.collectIsFocusedAsState()
            val lit by animated(if (index == selected) 1f else 0f, Bitrix.motion.toggle)
            Box(
                Modifier
                    .heightIn(min = 44.dp)
                    .ring(focused, 10.dp)
                    .selectable(index == selected, source, null, tab.enabled, Role.Tab) { onSelect(index) }
                    .padding(horizontal = 8.dp),
                Alignment.Center,
            ) {
                Text(tab.words(), weight = FontWeight.Medium, color = if (tab.enabled) mix(t.muted, t.ink, lit) else t.muted.copy(alpha = 0.55f))
            }
        }
    }
}

private fun Tab.words() = if (count == null) label else "$label  $count"

/** Picks one of two short options that are both visible. Screen readers announce [label]. */
@Composable
fun Choice(options: List<String>, selected: Int, onSelect: (Int) -> Unit, label: String, modifier: Modifier = Modifier) = Segments(
    options.map { Tab(it) },
    selected,
    onSelect,
    modifier.width(IntrinsicSize.Max).semantics { contentDescription = label },
    TabVariant.Segmented,
    Role.RadioButton,
)

@Composable
private fun Segments(tabs: List<Tab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier, variant: TabVariant, role: Role) {
    if (tabs.isEmpty()) return
    val t = Bitrix.tokens
    val segmented = variant == TabVariant.Segmented
    val inset = if (segmented) 3.dp else 0.dp
    val place by animated(selected.coerceIn(tabs.indices).toFloat(), Bitrix.motion.toggle)
    Row(
        modifier
            .heightIn(min = t.height)
            .drawBehind {
                fromStart {
                    val edge = inset.toPx()
                    val width = (size.width - 2 * edge) / tabs.size
                    val left = edge + width * place
                    if (segmented) {
                        drawRoundRect(t.border, cornerRadius = CornerRadius(t.radius.toPx()))
                        drawRoundRect(t.accent, Offset(left, edge), Size(width, size.height - 2 * edge), CornerRadius((t.radius - inset).toPx()))
                    } else {
                        val line = 1.dp.toPx()
                        val mark = 3.dp.toPx()
                        val pad = t.gap.toPx()
                        drawRect(t.border, Offset(0f, size.height - line), Size(size.width, line))
                        drawRoundRect(t.accent, Offset(left + pad, size.height - mark), Size(width - 2 * pad, mark), CornerRadius(mark / 2))
                    }
                }
            }
            .padding(inset)
            .selectableGroup(),
    ) {
        tabs.forEachIndexed { index, tab ->
            val source = remember { MutableInteractionSource() }
            val focused by source.collectIsFocusedAsState()
            val near = (1 - abs(place - index)).coerceAtLeast(0f)
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = t.height - inset * 2)
                    .ring(focused, t.radius - inset)
                    .selectable(index == selected, source, null, tab.enabled, role) { onSelect(index) }
                    .padding(horizontal = if (role == Role.Tab) 4.dp else 14.dp),
                Alignment.Center,
            ) {
                Text(
                    tab.words(),
                    size = t.fontSize,
                    weight = if (!segmented && index == selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = when {
                        !tab.enabled -> t.muted.copy(alpha = 0.55f)
                        else -> mix(t.muted, if (segmented) t.background else t.accent, near)
                    },
                )
            }
        }
    }
}
