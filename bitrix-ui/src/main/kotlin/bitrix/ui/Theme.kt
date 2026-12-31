package bitrix.ui

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Space between the edge of the screen and its content. */
val Edge = 24.dp

/** Space between blocks of a screen and between two buttons in a row. */
val Gap = 12.dp

/** Colors and sizes, the only source of style for components. */
@Immutable
data class Tokens(
    /** Whatever is selected, filled or the most important. */
    val accent: Color = Color(0xFFF4F4F4),
    val ink: Color = Color(0xFFF4F4F4),
    val muted: Color = Color(0xFF9A9A9A),
    /** The fill of cards, fields and secondary buttons. */
    val surface: Color = Color(0xFF161616),
    /** Tracks, dividers and everything that lies on [surface]. */
    val border: Color = Color(0xFF262626),
    val background: Color = Color(0xFF0A0A0A),
    /** Only for the text of an error. */
    val error: Color = Color(0xFFFF8A75),
    val height: Dp = 38.dp,
    val gap: Dp = 10.dp,
    val radius: Dp = 14.dp,
    val fontSize: TextUnit = 14.sp,
)

/** Durations in milliseconds. Animations turned off in the Android settings do not play here either. */
@Immutable
data class Motion(
    val hover: Int = 120,
    val toggle: Int = 140,
    val progress: Int = 250,
    /** A full turn of the spinner. Zero stops it. */
    val pulse: Int = 2600,
) {
    companion object {
        val Off = Motion(0, 0, 0, 0)
    }
}

private val LocalTokens = staticCompositionLocalOf { Tokens() }
private val LocalMotion = staticCompositionLocalOf { Motion() }

object Bitrix {
    val tokens: Tokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current
    val motion: Motion
        @Composable @ReadOnlyComposable
        get() = LocalMotion.current
}

/** The theme of an app. A nested one restyles only its own content: `BitrixTheme(Bitrix.tokens.copy(...))`. */
@Composable
fun BitrixTheme(tokens: Tokens = Bitrix.tokens, motion: Motion = Bitrix.motion, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalTokens provides tokens,
        LocalMotion provides motion,
        LocalTextSelectionColors provides TextSelectionColors(tokens.accent, tokens.accent.copy(alpha = 0.3f)),
        content = content,
    )
}
