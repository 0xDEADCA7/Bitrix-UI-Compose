package bitrix.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bitrix.ui.Bitrix
import bitrix.ui.Button
import bitrix.ui.Card
import bitrix.ui.Choice
import bitrix.ui.DropZone
import bitrix.ui.Dropdown
import bitrix.ui.Edge
import bitrix.ui.EmptyState
import bitrix.ui.Field
import bitrix.ui.Gap
import bitrix.ui.Icon
import bitrix.ui.IconButton
import bitrix.ui.Identity
import bitrix.ui.Kind
import bitrix.ui.ListItem
import bitrix.ui.Presence
import bitrix.ui.ProgressBar
import bitrix.ui.Search
import bitrix.ui.Setting
import bitrix.ui.Slider
import bitrix.ui.Spinner
import bitrix.ui.Switch
import bitrix.ui.Tab
import bitrix.ui.TabVariant
import bitrix.ui.Tabs
import bitrix.ui.Text
import bitrix.ui.TileProgress
import bitrix.ui.ToastStack
import bitrix.ui.Toasts
import kotlin.math.roundToInt

/** Every component of the library on one screen. */
@Composable
fun Gallery(modifier: Modifier = Modifier) {
    val toasts = remember { Toasts() }
    Column(modifier.padding(Edge), Arrangement.spacedBy(28.dp)) {
        Text("Bitrix UI Compose", size = 28.sp, weight = FontWeight.SemiBold)
        Buttons(toasts)
        Settings()
        Sections()
        Fields()
        Numbers()
        Records()
        Section("People") {
            Card {
                Identity("Ada Lovelace", "Online", face = 7, presence = Presence.Online)
                Identity("Alan Turing", "Was here yesterday", face = 4, presence = Presence.Offline)
                Identity("Grace Hopper", "No portrait yet")
            }
        }
        Section("Empty state") { EmptyState("Nothing found", "Try another word") }
        Section("Icons") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Icon.entries.forEach { Icon(it, size = 28.dp) }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
    Text(title, size = 20.sp, weight = FontWeight.SemiBold)
    content()
}

@Composable
private fun Buttons(toasts: Toasts) = Section("Buttons") {
    Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
        Button("Back", {}, Modifier.weight(1f))
        Button("Copy link", { toasts.push("Link copied") }, Modifier.weight(1f), Kind.Main)
    }
    Button("Not available yet", {}, Modifier.fillMaxWidth(), Kind.Off)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Gap), verticalArrangement = Arrangement.spacedBy(Gap)) {
        Button("Open", {}, height = 40.dp)
        Button("Save", {}, kind = Kind.Main, height = 40.dp)
        IconButton(Icon.Copy, "Copy", {})
        IconButton(Icon.Settings, "Settings", {}, filled = true)
    }
    ToastStack(toasts)
}

@Composable
private fun Settings() = Section("Settings") {
    var subtitles by remember { mutableStateOf(true) }
    var wifi by remember { mutableStateOf(false) }
    var units by remember { mutableIntStateOf(0) }
    var language by remember { mutableIntStateOf(0) }
    Card(rows = true) {
        Setting("Subtitles", note = "Saved next to the video") { Switch(subtitles, { subtitles = it }, "Subtitles") }
        Setting("Wi-Fi only") { Switch(wifi, { wifi = it }, "Wi-Fi only") }
        Setting("Units") { Choice(listOf("MB", "Mbit"), units, { units = it }, "Units") }
        Setting("Language") {
            Dropdown(listOf("English", "Русский", "Deutsch", "Español"), language, { language = it }, "Language", Modifier.width(148.dp))
        }
    }
}

@Composable
private fun Sections() = Section("Tabs") {
    var section by remember { mutableIntStateOf(0) }
    var filter by remember { mutableIntStateOf(1) }
    var page by remember { mutableIntStateOf(0) }
    Tabs(listOf(Tab("Translate"), Tab("Queue"), Tab("History")), page, { page = it }, variant = TabVariant.Plain)
    Tabs(listOf(Tab("File"), Tab("Link"), Tab("Queue", 3)), section, { section = it })
    Tabs(listOf(Tab("All"), Tab("New", 12), Tab("Archive", enabled = false)), filter, { filter = it }, variant = TabVariant.Underline)
}

@Composable
private fun Fields() = Section("Fields and files") {
    DropZone("Choose a video or audio", {}, note = "Several files at once are fine")
    Field(rememberTextFieldState(), "Device name")
    Field(rememberTextFieldState("secret"), "Password", password = true)
    Search(rememberTextFieldState("Laundromat"), "Name or role", "Clear search")
}

@Composable
private fun Numbers() = Section("Numbers and progress") {
    var volume by remember { mutableFloatStateOf(0.35f) }
    Card {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Volume", weight = FontWeight.Medium)
            Text("${(volume * 100).roundToInt()} %", color = Bitrix.tokens.muted)
        }
        Slider(volume, { volume = it }, "Volume")
        ProgressBar(volume, "Loading")
        TileProgress(volume, "Loading")
        TileProgress(null, "Loading")
        Row(horizontalArrangement = Arrangement.spacedBy(Gap), verticalAlignment = Alignment.CenterVertically) {
            Spinner("Loading")
            Text("Loading", color = Bitrix.tokens.muted)
        }
    }
    Text("Could not load the file", size = 14.sp, color = Bitrix.tokens.error)
}

@Composable
private fun Records() = Section("List") {
    var current by remember { mutableIntStateOf(0) }
    Column {
        ListItem("Tears of Steel", { current = 0 }, note = "12:14", selected = current == 0) { Icon(Icon.Image, size = 26.dp) }
        ListItem("Cosmos Laundromat", { current = 1 }, note = "12:11", selected = current == 1) { Icon(Icon.Image, size = 26.dp) }
        ListItem("Still loading", { current = 2 }, note = "—", selected = current == 2, faded = true) { Icon(Icon.Image, size = 26.dp) }
    }
}
