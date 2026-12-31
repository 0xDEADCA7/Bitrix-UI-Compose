package bitrix.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** A queue of short messages. The app keeps it: `remember { Toasts() }`. */
@Stable
class Toasts {
    internal class Notice(val message: String, val millis: Long)

    internal val notices = mutableStateListOf<Notice>()

    /** The time starts when the message appears on the screen. */
    fun push(message: String, millis: Long = 3000) {
        notices += Notice(message, millis)
    }
}

/** Shows up to three messages, the rest wait. Errors do not belong here, they must not disappear on their own. */
@Composable
fun ToastStack(toasts: Toasts, modifier: Modifier = Modifier) {
    val t = Bitrix.tokens
    val fade = Bitrix.motion.progress
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(t.gap)) {
        toasts.notices.take(VISIBLE).forEach { notice ->
            key(notice) {
                val shown = remember { Animatable(0f) }
                LaunchedEffect(notice) {
                    shown.animateTo(1f, tween(fade))
                    delay(notice.millis - 2L * fade)
                    shown.animateTo(0f, tween(fade))
                    toasts.notices -= notice
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = shown.value }
                        .heightIn(min = t.height)
                        .background(t.surface, RoundedCornerShape(t.radius))
                        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                        .padding(horizontal = t.gap),
                    Arrangement.spacedBy(t.gap),
                    Alignment.CenterVertically,
                ) {
                    Icon(Icon.Check, size = 14.dp, color = t.accent)
                    Text(notice.message, size = t.fontSize)
                }
            }
        }
    }
}

private const val VISIBLE = 3
