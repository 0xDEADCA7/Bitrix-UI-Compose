package bitrix.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val Geist = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold).map {
        Font(R.font.bitrix_geist, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

/** Текст шрифтом Geist. То, что не поместилось в [lines], заменяет многоточие. */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 15.sp,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Bitrix.tokens.ink,
    lines: Int = 1,
    align: TextAlign = TextAlign.Unspecified,
) = BasicText(text, modifier, textStyle(size, weight, color, align), overflow = TextOverflow.Ellipsis, maxLines = lines)

internal fun textStyle(size: TextUnit, weight: FontWeight, color: Color, align: TextAlign = TextAlign.Unspecified) = TextStyle(
    color = color,
    fontSize = size,
    fontWeight = weight,
    fontFamily = Geist,
    textAlign = align,
    // Крупные буквы без этого стоят слишком свободно.
    letterSpacing = if (size.value >= LARGE_TEXT) (-0.03).em else TextUnit.Unspecified,
    lineHeight = (size.value * LINE_HEIGHT).roundToInt().sp,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

private const val LARGE_TEXT = 28f
private const val LINE_HEIGHT = 1.3f
