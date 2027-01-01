<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/mark-dark.svg">
  <img alt="" src="docs/mark.svg" width="72">
</picture>

# Bitrix UI Compose

**Dark, minimal components for Android apps on Jetpack Compose**

[![CI](https://github.com/0xDEADCA7/Bitrix-UI-Compose/actions/workflows/ci.yml/badge.svg)](https://github.com/0xDEADCA7/Bitrix-UI-Compose/actions/workflows/ci.yml)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-444)](#quick-start)
[![Apache 2.0](https://img.shields.io/badge/license-Apache%202.0-444)](LICENSE)

<a href="#quick-start">Quick start</a> &nbsp;·&nbsp; <a href="#components">Components</a> &nbsp;·&nbsp; <a href="#theming">Theming</a> &nbsp;·&nbsp; <a href="ARCHITECTURE.md">Architecture</a>

<a href="https://github.com/0xDEADCA7/Bitrix-UI"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/en-desktop-dark.png"><img alt="Desktop version" src="docs/en-desktop.png" height="48"></picture></a>

<strong>English</strong> &nbsp;·&nbsp; <a href="README.ru.md">Русский</a>

</div>

<img width="100%" alt="Settings, a video library and a mixer built with Bitrix UI Compose" src="docs/cover.png">

The look of [Bitrix UI](https://github.com/0xDEADCA7/Bitrix-UI), a component set for Rust desktop apps, rebuilt for the phone. The colors, shapes and type are the same. Rows are taller, so a finger can hit them.

- **One style.** Every color and size comes from a single theme.
- **No Material.** The library needs only Compose Foundation.
- **Ready for real phones.** Components grow with large system text, mirror in right-to-left languages and are labeled for TalkBack.

## Quick start

You need Android 8 or newer, JDK 21 and Android SDK 37.1. The library is not on Maven yet, so clone it next to your app:

```sh
git clone https://github.com/0xDEADCA7/Bitrix-UI-Compose
```

Add it to `settings.gradle.kts`:

```kotlin
includeBuild("../Bitrix-UI-Compose")
```

And to `build.gradle.kts` of the app:

```kotlin
dependencies {
    implementation("bitrix.ui:bitrix-ui")
}
```

Then build a screen:

```kotlin
import bitrix.ui.*

@Composable
fun SettingsScreen(onSave: () -> Unit) = BitrixTheme {
    var subtitles by remember { mutableStateOf(true) }

    Column(
        Modifier.fillMaxSize().background(Bitrix.tokens.background).padding(Edge),
        Arrangement.spacedBy(Gap),
    ) {
        Card(rows = true) {
            Setting("Subtitles", note = "Saved next to the video") {
                Switch(subtitles, { subtitles = it }, "Subtitles")
            }
        }
        Button("Save settings", onSave, Modifier.fillMaxWidth(), Kind.Main)
    }
}
```

## Components

| Area | API |
| --- | --- |
| Actions | `Button`, `IconButton` |
| Selection | `Switch`, `Choice`, `Tabs`, `Dropdown` |
| Input | `Field`, `Search`, `Slider`, `DropZone` |
| Blocks and lists | `Card`, `Setting`, `ListItem`, `EmptyState`, `Avatar`, `Identity` |
| Progress and messages | `ProgressBar`, `TileProgress`, `Spinner`, `ToastStack` |
| Style | `BitrixTheme`, `Tokens`, `Motion`, `Text`, 17 vector icons in `Icon` |

<details>
<summary><strong>See all of them</strong></summary>
<br>
<img alt="Every component of the library on one screen" src="docs/gallery.png">
</details>

Checkboxes, PIN entry, QR codes, charts, tables and avatars are still to come. [What is left](ARCHITECTURE.md#not-ported-yet)

## Theming

Change a token once, and every component inside the theme follows.

```kotlin
BitrixTheme(Bitrix.tokens.copy(accent = Color(0xFF70E5BB))) {
    Button("Continue", onContinue, Modifier.fillMaxWidth(), Kind.Main)
}
```

Themes nest, so a part of a screen can have its own colors or density. `Motion.Off` stops animations, and the system setting that removes them works too.

## Development

```sh
./gradlew testDebugUnitTest lintDebug
./gradlew :showcase:installDebug
```

The tests also draw every component to `showcase/build/gallery.png`, no phone needed. The second command installs the showcase app.

## License

[Apache 2.0](LICENSE). The bundled Geist font is licensed under the [SIL Open Font License](licenses/Geist-OFL.txt).
