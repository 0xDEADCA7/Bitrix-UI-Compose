package bitrix.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A share from 0 to 1. Screen readers announce [label]. */
@Composable
fun ProgressBar(part: Float, label: String, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val t = Bitrix.tokens
    val known = fraction(part)
    val shown by animated(known, Bitrix.motion.progress)
    Canvas(
        modifier.fillMaxWidth().height(height).semantics {
            contentDescription = label
            progressBarRangeInfo = ProgressBarRangeInfo(known, 0f..1f)
        },
    ) {
        fromStart {
            val radius = CornerRadius(size.height / 2)
            drawRoundRect(t.border, cornerRadius = radius)
            drawRoundRect(t.accent, size = Size(size.width * shown, size.height), cornerRadius = radius)
        }
    }
}

/** Waiting without a known share. Screen readers announce [label]. */
@Composable
fun Spinner(label: String, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val t = Bitrix.tokens
    val turn = Bitrix.motion.pulse
    val angle = if (turn > 0) {
        rememberInfiniteTransition().animateFloat(0f, 360f, infiniteRepeatable(tween(turn, easing = LinearEasing)))
    } else {
        null
    }
    Canvas(
        modifier.size(size).semantics {
            contentDescription = label
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
    ) {
        val radius = this.size.minDimension * RADIUS
        val stroke = Stroke(radius * WIDTH)
        drawCircle(t.border, radius, style = stroke)
        drawArc(t.accent, angle?.value ?: 0f, ARC, false, center - Offset(radius, radius), Size(2 * radius, 2 * radius), style = stroke)
    }
}

private const val RADIUS = 0.44f
private const val WIDTH = 0.2f
private const val ARC = 165f
