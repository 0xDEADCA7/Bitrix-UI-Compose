package bitrix.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bitrix.ui.Bitrix
import bitrix.ui.Button
import bitrix.ui.Card
import bitrix.ui.Choice
import bitrix.ui.Dropdown
import bitrix.ui.Edge
import bitrix.ui.Field
import bitrix.ui.Gap
import bitrix.ui.Icon
import bitrix.ui.IconButton
import bitrix.ui.Kind
import bitrix.ui.ListItem
import bitrix.ui.ProgressBar
import bitrix.ui.Search
import bitrix.ui.Setting
import bitrix.ui.Slider
import bitrix.ui.Spinner
import bitrix.ui.Switch
import bitrix.ui.Tab
import bitrix.ui.Tabs
import bitrix.ui.Text
import bitrix.ui.ToastStack
import bitrix.ui.Toasts

/** Обложка для README: три экрана, собранные из компонентов библиотеки. */
@Composable
internal fun Cover(modifier: Modifier) {
    val t = Bitrix.tokens
    Row(
        modifier
            .background(t.surface)
            .drawBehind {
                val step = 20.dp.toPx()
                for (x in 1..(size.width / step).toInt()) for (y in 1..(size.height / step).toInt()) {
                    drawCircle(t.border, 1.dp.toPx(), Offset(x * step - step / 2, y * step - step / 2))
                }
            }
            .padding(32.dp),
        Arrangement.spacedBy(20.dp),
    ) {
        Panel("Settings", "Subtitles, loading and language.", Icon.Settings) {
            Card(rows = true) {
                Setting("Subtitles", note = "Saved next to the video") { Switch(true, {}, "") }
                Setting("Wi-Fi only") { Switch(false, {}, "") }
                Setting("Units") { Choice(listOf("MB", "Mbit"), 0, {}, "") }
                Setting("Language") { Dropdown(listOf("English"), 0, {}, "", Modifier.width(136.dp)) }
            }
            Spacer(Modifier.weight(1f))
            Button("Save settings", {}, Modifier.fillMaxWidth(), Kind.Main)
        }
        Panel("Library", "Videos on this phone.", Icon.Folder) {
            Search(rememberTextFieldState(), "Find a video", "")
            Tabs(listOf(Tab("All"), Tab("New", 2), Tab("Done")), 0, {})
            Column {
                ListItem("Tears of Steel", {}, note = "12:14", selected = true) { Icon(Icon.Image, size = 26.dp) }
                ListItem("Cosmos Laundromat", {}, note = "12:11") { Icon(Icon.Image, size = 26.dp) }
                ListItem("Sintel", {}, note = "14:48") { Icon(Icon.Image, size = 26.dp) }
                ListItem("Spring", {}, note = "Loading", faded = true) { Icon(Icon.Image, size = 26.dp) }
            }
            Spacer(Modifier.weight(1f))
            ToastStack(remember { Toasts().apply { push("Link copied", 1_000_000) } })
            Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
                Button("Back", {}, Modifier.weight(1f))
                Button("Open", {}, Modifier.weight(1f), Kind.Main)
            }
        }
        Panel("Mixer", "Balance the voice and the original.", Icon.Copy) {
            Field(rememberTextFieldState("Evening preset"), "Name")
            Card {
                Volume("Original", 0.15f)
                Volume("Voice", 0.85f)
            }
            Card {
                Row(horizontalArrangement = Arrangement.spacedBy(Gap), verticalAlignment = Alignment.CenterVertically) {
                    Spinner("", size = 20.dp)
                    Text("Translating", Modifier.weight(1f), weight = FontWeight.Medium)
                    Text("64 %", size = 14.sp, color = Bitrix.tokens.muted)
                }
                ProgressBar(0.64f, "")
            }
            Spacer(Modifier.weight(1f))
            Button("Cancel", {}, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun RowScope.Panel(title: String, note: String, icon: Icon, content: @Composable ColumnScope.() -> Unit) {
    val t = Bitrix.tokens
    val shape = RoundedCornerShape(36.dp)
    Column(
        Modifier.weight(1f).height(540.dp).background(t.background, shape).border(1.dp, t.border, shape).padding(Edge),
        Arrangement.spacedBy(Gap),
    ) {
        Row(Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                Text(title, size = 22.sp, weight = FontWeight.SemiBold)
                Text(note, size = 14.sp, color = t.muted)
            }
            IconButton(icon, "", {})
        }
        content()
    }
}

@Composable
private fun Volume(name: String, value: Float) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Text(name, weight = FontWeight.Medium)
        Text("${(value * 100).toInt()} %", size = 14.sp, color = Bitrix.tokens.muted)
    }
    Slider(value, {}, "")
}
