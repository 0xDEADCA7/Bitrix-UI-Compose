package bitrix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A line of input, or a box of [lines] lines that scrolls inside. The text lives in [state], create it with `rememberTextFieldState()`. */
@Composable
fun Field(
    state: TextFieldState,
    hint: String,
    modifier: Modifier = Modifier,
    password: Boolean = false,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    onDone: KeyboardActionHandler? = null,
    lines: Int = 1,
) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val look = modifier
        .fillMaxWidth()
        .ring(focused, t.radius)
        .background(t.surface, RoundedCornerShape(t.radius))
        .semantics { contentDescription = hint }
    val style = textStyle(t.fontSize, FontWeight.Normal, t.ink)
    val cursor = SolidColor(t.accent)
    val decorator = Hinted(state, hint, t.gap, t.height, if (lines == 1) 0.dp else t.gap)
    if (password) {
        BasicSecureTextField(
            state, look, textStyle = style, keyboardOptions = keyboard, onKeyboardAction = onDone,
            interactionSource = source, cursorBrush = cursor, decorator = decorator,
        )
    } else {
        BasicTextField(
            state, look, textStyle = style, keyboardOptions = keyboard, onKeyboardAction = onDone,
            lineLimits = if (lines == 1) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(lines, lines), interactionSource = source, cursorBrush = cursor, decorator = decorator,
        )
    }
}

/** Searches a list. A cross labeled [clearLabel] appears together with the text. */
@Composable
fun Search(state: TextFieldState, hint: String, clearLabel: String, modifier: Modifier = Modifier) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    Row(
        modifier
            .fillMaxWidth()
            .ring(focused, t.radius)
            .background(t.surface, RoundedCornerShape(t.radius)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(t.height)) {
            val stroke = 1.65.dp.toPx()
            val lens = center - Offset(0f, 1.dp.toPx())
            drawCircle(t.muted, 6.dp.toPx(), lens, style = Stroke(stroke))
            drawLine(t.muted, lens + Offset(4.5.dp.toPx(), 4.5.dp.toPx()), lens + Offset(9.dp.toPx(), 9.dp.toPx()), stroke)
        }
        BasicTextField(
            state,
            Modifier.weight(1f).semantics { contentDescription = hint },
            textStyle = textStyle(t.fontSize, FontWeight.Normal, t.ink),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = source,
            cursorBrush = SolidColor(t.accent),
            decorator = Hinted(state, hint, 0.dp, t.height),
        )
        if (state.text.isNotEmpty()) IconButton(Icon.Close, clearLabel, state::clearText, size = t.height)
    }
}

/** Shows a hint while the text is empty. */
private class Hinted(private val state: TextFieldState, private val hint: String, private val pad: Dp, private val height: Dp, private val above: Dp = 0.dp) : TextFieldDecorator {
    @Composable
    override fun Decoration(innerTextField: @Composable () -> Unit) = Box(Modifier.heightIn(min = height).padding(pad, above), if (above > 0.dp) Alignment.TopStart else Alignment.CenterStart) {
        if (state.text.isEmpty()) Text(hint, size = Bitrix.tokens.fontSize, color = Bitrix.tokens.muted)
        innerTextField()
    }
}
