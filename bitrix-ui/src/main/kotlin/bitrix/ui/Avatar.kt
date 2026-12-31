package bitrix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class Presence { Online, Away, Busy, Offline }

/** A portrait. The same [face] always gives the same drawing, without it the initials of [name] are shown. */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp, face: Long? = null, presence: Presence? = null) {
    val t = Bitrix.tokens
    val dot = when (presence) {
        Presence.Online, null -> t.accent
        Presence.Away -> t.muted
        Presence.Busy -> mix(t.accent, t.muted, 0.5f)
        Presence.Offline -> mix(t.muted, t.background, 0.5f)
    }
    Box(modifier.size(size).semantics { contentDescription = name }, Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(t.border, cornerRadius = CornerRadius(this.size.width * (t.radius / t.height)))
            if (face != null) face(face, t)
        }
        if (face == null) Text(initials(name), size = (size.value * 0.38f).sp, weight = FontWeight.SemiBold)
        if (presence != null) {
            Canvas(Modifier.fillMaxSize()) {
                val side = this.size.width
                val at = center + Offset(side * 0.337f, side * 0.337f)
                drawCircle(t.background, side * 0.151f, at)
                drawCircle(dot, side * 0.105f, at)
            }
        }
    }
}

/** A portrait with a name and a [detail] under it. */
@Composable
fun Identity(name: String, detail: String, modifier: Modifier = Modifier, face: Long? = null, presence: Presence? = null) {
    val t = Bitrix.tokens
    Row(modifier.heightIn(min = 56.dp), Arrangement.spacedBy(t.gap), Alignment.CenterVertically) {
        Avatar(name, face = face, presence = presence)
        Column {
            Text(name, size = t.fontSize, weight = FontWeight.SemiBold)
            Text(detail, size = (t.fontSize.value - 1.5f).sp, color = t.muted, lines = 2)
        }
    }
}

internal fun initials(name: String): String {
    val words = name.split(' ').filter(String::isNotBlank)
    if (words.isEmpty()) return "?"
    // A code point, so that an emoji does not fall apart.
    return listOfNotNull(words.first(), words.last().takeIf { words.size > 1 })
        .joinToString("") { String(Character.toChars(it.codePointAt(0))) }
        .uppercase()
}

private fun DrawScope.face(seed: Long, t: Tokens) {
    val side = size.width
    fun at(x: Float, y: Float) = center + Offset(x * side, y * side)
    fun kind(count: Int) = Math.floorMod(seed, count.toLong()).toInt()
    val turn = if (kind(2) == 0) -0.045f else 0.045f
    val eyes = turn * 1.8f
    val head = Size(side * 0.68f, side * 0.57f)
    drawRoundRect(
        mix(t.border, t.ink, 0.82f),
        at(turn, 0.02f) - Offset(head.width / 2, head.height / 2),
        head,
        CornerRadius((0.16f + 0.05f * kind(4)) * side),
    )
    for (x in listOf(-0.125f, 0.125f)) {
        val eye = at(eyes + x, -0.035f)
        if (kind(3) == 1) {
            drawCircle(t.border, side * 0.089f, eye, style = Stroke(side * 0.023f))
            drawLine(t.border, at(eyes - 0.037f, -0.035f), at(eyes + 0.037f, -0.035f), side * 0.02f)
        }
        if (x > 0 && kind(4) == 2) {
            val wink = Offset(side * 0.044f, 0f)
            drawLine(t.border, eye - wink, eye + wink, side * 0.035f)
        } else {
            drawCircle(t.border, side * 0.036f, eye)
        }
    }
    val smile = Path()
    for (step in 0..10) {
        val x = step / 5f - 1
        val point = at(eyes + x * 0.087f, 0.116f + if (kind(5) == 3) 0f else 0.04f * (1 - x * x))
        if (step == 0) smile.moveTo(point.x, point.y) else smile.lineTo(point.x, point.y)
    }
    drawPath(smile, t.border, style = Stroke(0.032f * side))
}
