package bitrix.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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

enum class TabVariant { Segmented, Underline }

/** Переключает разделы одного экрана, от 2 до 5 вкладок. */
@Composable
fun Tabs(tabs: List<Tab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, variant: TabVariant = TabVariant.Segmented) =
    Segments(tabs, selected, onSelect, modifier.fillMaxWidth(), variant, Role.Tab)

/** Выбор из двух коротких вариантов, которые видны сразу. [label] читает экранный диктор. */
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
                    if (tab.count == null) tab.label else "${tab.label}  ${tab.count}",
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
