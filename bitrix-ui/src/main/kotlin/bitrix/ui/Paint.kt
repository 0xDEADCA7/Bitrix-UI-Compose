package bitrix.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// What all components draw: press feedback, the focus ring and the arrow.

/** Mixes colors the way egui does. The built-in `lerp` works in another color space and gives other shades. */
internal fun mix(from: Color, to: Color, part: Float) = Color(
    from.red + (to.red - from.red) * part,
    from.green + (to.green - from.green) * part,
    from.blue + (to.blue - from.blue) * part,
    from.alpha + (to.alpha - from.alpha) * part,
)

/** A share from 0 to 1 out of any number, even NaN. */
internal fun fraction(value: Float) = if (value.isNaN()) 0f else value.coerceIn(0f, 1f)

@Composable
internal fun animated(target: Float, millis: Int): State<Float> = animateFloatAsState(target, tween(millis, easing = LinearEasing))

/** A fill that gets lighter under a finger or a pointer. */
@Composable
internal fun Modifier.plate(source: InteractionSource, fill: Color, radius: Dp): Modifier {
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val lit by animated(if (hovered || focused) 1f else 0f, Bitrix.motion.hover)
    val light = fill.luminance() > 0.5f
    return drawBehind {
        val color = when {
            pressed && light -> PressedLight
            pressed -> mix(fill, Color.White, PRESS)
            light -> mix(fill, Color.White, lit)
            else -> mix(fill, Color.White, HOVER * lit)
        }
        drawRoundRect(color, cornerRadius = CornerRadius(radius.toPx()))
    }.ring(focused, radius)
}

/** A ring around what the keyboard has selected and around a text field in use. */
@Composable
internal fun Modifier.ring(visible: Boolean, radius: Dp): Modifier {
    val ink = Bitrix.tokens.ink
    return drawBehind {
        if (!visible) return@drawBehind
        val out = RingDistance.toPx()
        drawRoundRect(
            ink,
            Offset(-out, -out),
            Size(size.width + 2 * out, size.height + 2 * out),
            CornerRadius((radius + RingDistance).toPx()),
            Stroke(RingWidth.toPx()),
        )
    }
}

/** An arrow that points down, or up when [turn] is 1. */
internal fun DrawScope.chevron(color: Color, turn: Float) {
    val wing = 5.dp.toPx()
    val tip = 2.5.dp.toPx() * (1 - 2 * turn)
    val path = Path().apply {
        moveTo(center.x - wing, center.y - tip)
        lineTo(center.x, center.y + tip)
        lineTo(center.x + wing, center.y - tip)
    }
    drawPath(path, color, style = Stroke(1.7.dp.toPx()))
}

/** Draws from left to right, and mirrored in right-to-left languages. */
internal fun DrawScope.fromStart(draw: DrawScope.() -> Unit) =
    if (layoutDirection == LayoutDirection.Rtl) scale(-1f, 1f, block = draw) else draw()

private val PressedLight = Color(0xFFD2D2D2)
private const val HOVER = 0.07f
private const val PRESS = 0.14f
private val RingDistance = 3.dp
private val RingWidth = 1.5.dp
