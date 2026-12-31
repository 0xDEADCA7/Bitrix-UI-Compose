package bitrix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class Kind {
    /** The one main action of a screen. */
    Main,

    /** Every other action. */
    Alt,

    /** The action is not available yet. */
    Off,
}

/**
 * A button with a caption. Inside a row use a height of 36–44, and the width follows the text.
 *
 * A height of 56 is for the action of a screen. Give such a button a width, its side padding is narrow.
 */
@Composable
fun Button(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: Kind = Kind.Alt, height: Dp = 56.dp) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    val large = height > 50.dp
    Box(
        modifier
            .heightIn(min = height)
            .plate(source, if (kind == Kind.Main) t.accent else t.surface, if (large) 20.dp else 17.dp)
            .clickable(source, null, enabled = kind != Kind.Off, role = Role.Button, onClick = onClick)
            .padding(horizontal = if (large) 8.dp else 16.dp),
        Alignment.Center,
    ) {
        val ink = when (kind) {
            Kind.Main -> t.background
            Kind.Alt -> t.ink
            Kind.Off -> t.muted
        }
        Text(text, size = if (large) 16.sp else 15.sp, weight = FontWeight.SemiBold, color = ink)
    }
}

/** An action without a caption. Screen readers announce [label]. Use [filled] on a card. */
@Composable
fun IconButton(icon: Icon, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 40.dp, filled: Boolean = false) {
    val t = Bitrix.tokens
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val lit by animated(if (pressed || hovered) 1f else 0f, Bitrix.motion.hover)
    val look = if (filled) {
        Modifier.plate(source, t.surface, 13.dp)
    } else {
        Modifier.background(t.border.copy(alpha = lit), RoundedCornerShape(12.dp)).ring(focused, 12.dp)
    }
    Box(
        modifier
            .size(size)
            .then(look)
            .clickable(source, null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        Alignment.Center,
    ) {
        Icon(icon, color = if (filled) t.ink else mix(t.muted, t.ink, lit))
    }
}
