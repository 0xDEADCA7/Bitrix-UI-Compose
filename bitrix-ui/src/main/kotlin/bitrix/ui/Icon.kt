package bitrix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class Icon { P2p, Lan, Torrent, Tor, Ngrok, Plus, Close, Minimize, Settings, Copy, Check, Back, Image, Paste, Folder, People, Lock }

/** An icon without a label. If it means something on its own, describe it with `Modifier.semantics`. */
@Composable
fun Icon(icon: Icon, modifier: Modifier = Modifier, size: Dp = 20.dp, color: Color = Bitrix.tokens.ink) =
    Canvas(modifier.size(size)) { icon(icon, color) }

/** The same drawings as in `icons.rs`, on a 24 × 24 grid. */
private fun DrawScope.icon(icon: Icon, color: Color) = scale(size.minDimension / GRID, Offset.Zero) {
    fun square(x: Float, y: Float, width: Float, height: Float, radius: Float, filled: Boolean = false) = drawRoundRect(
        color, Offset(x, y), Size(width, height), CornerRadius(radius), if (filled) Fill else Stroke(STROKE),
    )

    fun line(vararg points: Float) {
        val path = Path().apply {
            moveTo(points[0], points[1])
            for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
        }
        drawPath(path, color, style = Stroke(STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    when (icon) {
        Icon.P2p -> {
            square(3f, 13f, 8f, 8f, 2.5f)
            square(13f, 3f, 8f, 8f, 2.5f)
            line(10.4f, 13.6f, 13.6f, 10.4f)
        }
        Icon.Lan -> {
            square(9f, 3f, 6f, 6f, 2f)
            square(3f, 15f, 6f, 6f, 2f)
            square(15f, 15f, 6f, 6f, 2f)
            line(12f, 9f, 12f, 12f)
            line(6f, 15f, 6f, 12f, 18f, 12f, 18f, 15f)
        }
        Icon.Torrent -> {
            square(3f, 3f, 8f, 8f, 2.5f)
            square(13f, 3f, 8f, 8f, 2.5f)
            square(3f, 13f, 8f, 8f, 2.5f)
            square(12.2f, 12.2f, 9.6f, 9.6f, 3.2f, filled = true)
        }
        Icon.Tor -> {
            square(3f, 3f, 18f, 18f, 6f)
            square(7f, 7f, 10f, 10f, 3.5f)
            square(10.4f, 10.4f, 3.2f, 3.2f, 1.2f, filled = true)
        }
        Icon.Ngrok -> for (radius in listOf(8f, 3f)) {
            val arch = Path().apply {
                moveTo(12 - radius, 20f)
                lineTo(12 - radius, 12f)
                arcTo(Rect(Offset(12f, 12f), radius), 180f, 180f, false)
                lineTo(12 + radius, 20f)
            }
            drawPath(arch, color, style = Stroke(STROKE, cap = StrokeCap.Round))
        }
        Icon.Plus -> {
            line(12f, 5f, 12f, 19f)
            line(5f, 12f, 19f, 12f)
        }
        Icon.Close -> {
            line(7f, 7f, 17f, 17f)
            line(17f, 7f, 7f, 17f)
        }
        Icon.Minimize -> line(7f, 12f, 17f, 12f)
        Icon.Settings -> {
            line(4f, 8f, 13f, 8f)
            line(19f, 8f, 20f, 8f)
            line(4f, 16f, 5f, 16f)
            line(11f, 16f, 20f, 16f)
            square(13f, 5f, 6f, 6f, 2f)
            square(5f, 13f, 6f, 6f, 2f)
        }
        Icon.Copy -> {
            square(9f, 9f, 11f, 11f, 3f)
            line(5.5f, 14.8f, 4.4f, 13.8f, 4f, 12.8f, 4f, 7f, 4.9f, 4.9f, 7f, 4f, 13f, 4f, 14.4f, 4.5f, 15f, 5.2f)
        }
        Icon.Check -> line(5f, 12.5f, 10f, 17.5f, 19f, 7f)
        Icon.Back -> line(14f, 6f, 8f, 12f, 14f, 18f)
        Icon.Image -> {
            square(3f, 3f, 18f, 18f, 5f)
            line(4f, 17f, 9f, 12f, 13f, 16f, 15f, 14f, 20f, 19f)
            square(14.5f, 7f, 2f, 2f, 1f, filled = true)
        }
        Icon.Paste -> {
            square(5f, 5f, 14f, 16f, 4f)
            square(9f, 3f, 6f, 4f, 1.5f, filled = true)
        }
        Icon.Folder -> line(
            3f, 8f, 3.9f, 5.9f, 6f, 5f, 9f, 5f, 11f, 7f, 18f, 7f, 20.1f, 7.9f, 21f, 10f,
            21f, 16f, 20.1f, 18.1f, 18f, 19f, 6f, 19f, 3.9f, 18.1f, 3f, 16f, 3f, 8f,
        )
        Icon.People -> {
            square(8f, 4f, 8f, 8f, 3f)
            line(4f, 20f, 4f, 19f, 4.9f, 16.9f, 7f, 16f, 17f, 16f, 19.1f, 16.9f, 20f, 19f, 20f, 20f)
        }
        Icon.Lock -> {
            square(4f, 11f, 16f, 10f, 3.5f)
            line(8f, 11f, 8f, 7f, 8.9f, 4.9f, 11f, 4f, 13f, 4f, 15.1f, 4.9f, 16f, 7f, 16f, 11f)
        }
    }
}

private const val GRID = 24f
private const val STROKE = 1.75f
