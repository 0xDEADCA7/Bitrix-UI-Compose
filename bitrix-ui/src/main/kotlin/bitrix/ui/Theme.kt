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

/** Отступ от края экрана до содержимого. */
val Edge = 24.dp

/** Просвет между блоками экрана и между двумя кнопками в ряду. */
val Gap = 12.dp

/** Цвета и размеры. Компоненты берут стиль только отсюда. */
@Immutable
data class Tokens(
    /** Выбранное, заполненное, главное. */
    val accent: Color = Color(0xFFF4F4F4),
    val ink: Color = Color(0xFFF4F4F4),
    val muted: Color = Color(0xFF9A9A9A),
    /** Заливка карточек, полей и второстепенных кнопок. */
    val surface: Color = Color(0xFF161616),
    /** Дорожки, разделители и всё, что лежит на [surface]. */
    val border: Color = Color(0xFF262626),
    val background: Color = Color(0xFF0A0A0A),
    /** Только текст ошибки. */
    val error: Color = Color(0xFFFF8A75),
    val height: Dp = 38.dp,
    val gap: Dp = 10.dp,
    val radius: Dp = 14.dp,
    val fontSize: TextUnit = 14.sp,
)

/** Длительности в миллисекундах. Если анимации выключены в настройках Android, они не играют и здесь. */
@Immutable
data class Motion(
    val hover: Int = 120,
    val toggle: Int = 140,
    val progress: Int = 250,
    /** Полный оборот индикатора ожидания. Ноль останавливает его. */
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

/** Тема приложения. Вложенная меняет стиль только у своего содержимого: `BitrixTheme(Bitrix.tokens.copy(...))`. */
@Composable
fun BitrixTheme(tokens: Tokens = Bitrix.tokens, motion: Motion = Bitrix.motion, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalTokens provides tokens,
        LocalMotion provides motion,
        LocalTextSelectionColors provides TextSelectionColors(tokens.accent, tokens.accent.copy(alpha = 0.3f)),
        content = content,
    )
}
