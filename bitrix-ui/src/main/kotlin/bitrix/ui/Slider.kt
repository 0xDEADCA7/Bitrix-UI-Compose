package bitrix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * One number from [range]. A [step] above zero makes the value move in steps.
 *
 * [onRelease] is called when the thumb is let go. Slow work such as seeking a video belongs there.
 */
@Composable
fun Slider(
    value: Float,
    onChange: (Float) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    step: Float = 0f,
    onRelease: () -> Unit = {},
) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    var held by remember { mutableStateOf(false) }
    val grown by animated(if (held) 1f else 0f, Bitrix.motion.hover)
    val part = partOf(value, range)
    val change by rememberUpdatedState { to: Float -> onChange(valueAt(to, range, step)) }
    val release by rememberUpdatedState(onRelease)
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    fun jump(to: Float) {
        change(to)
        release()
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(t.height)
            .ring(focused, t.radius)
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(range), range)
                setProgress { jump(partOf(it, range)); true }
            }
            .onKeyEvent { event ->
                val move = if (step > 0) step / (range.endInclusive - range.start) else KEY_STEP
                val to = when (event.key) {
                    Key.DirectionLeft -> part + if (mirrored) move else -move
                    Key.DirectionRight -> part + if (mirrored) -move else move
                    Key.MoveHome -> 0f
                    Key.MoveEnd -> 1f
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) jump(to)
                true
            }
            .focusable(interactionSource = source)
            .pointerInput(mirrored) {
                fun at(x: Float): Float {
                    val edge = THUMB.toPx()
                    val place = fraction((x - edge) / (size.width - 2 * edge))
                    return if (mirrored) 1 - place else place
                }
                awaitEachGesture {
                    // A finger that moves up or down scrolls the screen and leaves the value alone.
                    val down = awaitFirstDown()
                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { event, _ ->
                        event.consume()
                        change(at(event.position.x))
                    }
                    if (drag != null) {
                        held = true
                        horizontalDrag(drag.id) {
                            it.consume()
                            change(at(it.position.x))
                        }
                        held = false
                        release()
                    } else if (currentEvent.changes.any { it.id == down.id && it.changedToUp() }) {
                        jump(at(down.position.x))
                    }
                }
            },
    ) {
        fromStart {
            val edge = THUMB.toPx()
            val track = edge * TRACK
            val top = center.y - track / 2
            val x = edge + (size.width - 2 * edge) * part
            val radius = CornerRadius(track / 2)
            drawRoundRect(t.border, Offset(edge, top), Size(size.width - 2 * edge, track), radius)
            drawRoundRect(t.accent, Offset(edge, top), Size(x - edge, track), radius)
            val thumb = edge * (REST + (1 - REST) * grown)
            drawCircle(t.accent, thumb, Offset(x, center.y))
            drawCircle(t.background, thumb, Offset(x, center.y), style = Stroke(1.dp.toPx()))
        }
    }
}

internal fun partOf(value: Float, range: ClosedFloatingPointRange<Float>) = fraction((value - range.start) / (range.endInclusive - range.start))

internal fun valueAt(part: Float, range: ClosedFloatingPointRange<Float>, step: Float): Float {
    val span = range.endInclusive - range.start
    val value = span * fraction(part)
    val snapped = if (step > 0) (value / step).roundToInt() * step else value
    // The last step may be shorter than the others, but the end is always reachable.
    return if (part >= 1f) range.endInclusive else (range.start + snapped).coerceIn(range)
}

private val THUMB = 12.dp
private const val REST = 0.82f
private const val TRACK = 0.5f
private const val KEY_STEP = 0.01f
