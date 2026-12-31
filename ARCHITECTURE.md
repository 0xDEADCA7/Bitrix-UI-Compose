# Architecture

Two Gradle modules.

| Module | Responsibility |
| --- | --- |
| `bitrix-ui` | The library. Depends only on Compose Foundation |
| `showcase` | An app with every component on one screen. The library knows nothing about it |

## Library layers

Dependencies go from top to bottom.

1. **Components:** `Buttons`, `Switch`, `Tabs`, `Dropdown`, `Field`, `Slider`, `Progress`, `Card`, `Lists`, `Toasts`. They barely know about each other.
2. **Drawing:** `Paint` (press feedback, focus ring, arrow, color mixing), `Text`, `Icon`.
3. **Style:** `Theme` with `Tokens` and `Motion`.

## Decisions

- **One source of style.** Sizes and colors come from [DESIGN_SYSTEM.md](https://github.com/0xDEADCA7/Bitrix-UI/blob/main/DESIGN_SYSTEM.md) and the code of Bitrix UI at `ce1f25d`. Changes go from there to here, never the other way.
- **No Material.** Its components cannot match the design exactly, and every app would have to ship it.
- **The app owns the state.** A component shows a value and reports a change. Two exceptions: the text of a field lives in `TextFieldState`, and the message queue lives in `Toasts`.
- **Tokens nest.** `Card` makes `surface` and `border` one shade lighter for its content, so components stand out on it without extra setup.
- **Screen reader labels are required** wherever a component has no text of its own.

## Differences from the desktop version

| What | Desktop | Android | Why |
| --- | --- | --- | --- |
| `ListItem` row | 38 | 44 | A finger is larger than a pointer |
| Row of an open dropdown | 37 | 42 | Same |
| Text size | Points | `sp`, the component grows | Large text in the phone settings |
| `Slider` | Reacts at once | Waits for a sideways move or a tap | Scrolling the screen would change the value |
| Animations | `Motion::OFF` | `Motion.Off` and the Android setting | One switch for the whole phone |

## Not ported yet

1. **Forms and actions:** `Checkbox`, `Radio`, `Chip`, `Badge`, `Favorite`, `HoldButton`, `RangeSlider`, `Knob`, `ReorderList`, `Menu`.
2. **Progress and data:** transfer screens, `TileProgress`, `Stepper`, `Skeleton`, `LoadingCard`, `RingProgress`, `AnimatedCounter`, charts and sound.
3. **People and catalog:** `Avatar`, `Identity`, `Table`, `Pagination`, `Poster`, `Banner`, `Filmstrip`.
4. **Codes and access:** `PinPad`, `PinInput`, `NumericKeypad`, `Qr`.
5. **Style:** the Manrope, Onest and JetBrains Mono fonts, the Tabler and Phosphor icon sets.

A phone does not need the `WindowFrame` window border, `DropZone` or tabs in the window title.
