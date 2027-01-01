<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/mark-dark.svg">
  <img alt="" src="docs/mark.svg" width="72">
</picture>

# Bitrix UI Compose

**Тёмные минималистичные компоненты для Android-приложений на Jetpack Compose**

[![CI](https://github.com/0xDEADCA7/Bitrix-UI-Compose/actions/workflows/ci.yml/badge.svg)](https://github.com/0xDEADCA7/Bitrix-UI-Compose/actions/workflows/ci.yml)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-444)](#быстрый-старт)
[![Apache 2.0](https://img.shields.io/badge/license-Apache%202.0-444)](LICENSE)

<a href="#быстрый-старт">Быстрый старт</a> &nbsp;·&nbsp; <a href="#компоненты">Компоненты</a> &nbsp;·&nbsp; <a href="#тема">Тема</a> &nbsp;·&nbsp; <a href="ARCHITECTURE.md">Архитектура (на английском)</a>

<a href="https://github.com/0xDEADCA7/Bitrix-UI/blob/main/README.ru.md"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/ru-desktop-dark.png"><img alt="Версия для ПК" src="docs/ru-desktop.png" height="48"></picture></a>

<a href="README.md">English</a> &nbsp;·&nbsp; <strong>Русский</strong>

</div>

<img width="100%" alt="Настройки, список видео и микшер, собранные из Bitrix UI Compose" src="docs/cover.png">

Стиль [Bitrix UI](https://github.com/0xDEADCA7/Bitrix-UI), набора компонентов для программ на Rust, собранный заново для телефона. Цвета, формы и шрифт те же. Строки выше, чтобы в них было легко попасть пальцем.

- **Единый стиль.** Все цвета и размеры берутся из одной темы.
- **Без Material.** Библиотеке нужен только Compose Foundation.
- **Для настоящих телефонов.** Компоненты растут вместе с крупным шрифтом, отражаются в языках с письмом справа налево и подписаны для TalkBack.

## Быстрый старт

Нужны Android 8 или новее, JDK 21 и Android SDK 37.1. В Maven библиотеки пока нет, поэтому склонируй её рядом со своим приложением:

```sh
git clone https://github.com/0xDEADCA7/Bitrix-UI-Compose
```

Добавь её в `settings.gradle.kts`:

```kotlin
includeBuild("../Bitrix-UI-Compose")
```

И в `build.gradle.kts` приложения:

```kotlin
dependencies {
    implementation("bitrix.ui:bitrix-ui")
}
```

Теперь можно собрать экран:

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
            Setting("Субтитры", note = "Файл появится рядом с видео") {
                Switch(subtitles, { subtitles = it }, "Субтитры")
            }
        }
        Button("Сохранить", onSave, Modifier.fillMaxWidth(), Kind.Main)
    }
}
```

## Компоненты

| Группа | Что есть |
| --- | --- |
| Действия | `Button`, `IconButton` |
| Выбор | `Switch`, `Choice`, `Tabs`, `Dropdown` |
| Ввод | `Field`, `Search`, `Slider`, `DropZone` |
| Блоки и списки | `Card`, `Setting`, `ListItem`, `EmptyState`, `Avatar`, `Identity` |
| Процесс и сообщения | `ProgressBar`, `TileProgress`, `Spinner`, `ToastStack` |
| Стиль | `BitrixTheme`, `Tokens`, `Motion`, `Text`, 17 векторных иконок `Icon` |

<details>
<summary><strong>Посмотреть все</strong></summary>
<br>
<img alt="Все компоненты библиотеки на одном экране" src="docs/gallery.png">
</details>

Галочки, ввод PIN, QR-коды, графики, таблицы и аватары ещё впереди. [Что осталось перенести, на английском](ARCHITECTURE.md#not-ported-yet)

## Тема

Поменяй токен один раз, и за ним изменятся все компоненты внутри темы.

```kotlin
BitrixTheme(Bitrix.tokens.copy(accent = Color(0xFF70E5BB))) {
    Button("Продолжить", onContinue, Modifier.fillMaxWidth(), Kind.Main)
}
```

Темы вкладываются друг в друга, поэтому у части экрана могут быть свои цвета и размеры. `Motion.Off` выключает анимации, системная настройка Android тоже действует.

## Разработка

```sh
./gradlew testDebugUnitTest lintDebug
./gradlew :showcase:installDebug
```

Тесты заодно рисуют все компоненты в `showcase/build/gallery.png`, телефон для этого не нужен. Вторая команда ставит на телефон приложение-витрину.

## Лицензия

[Apache 2.0](LICENSE). Шрифт Geist распространяется по [SIL Open Font License](licenses/Geist-OFL.txt).
