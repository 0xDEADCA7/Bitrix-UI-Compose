# Rules for AI agents

- The style comes from [DESIGN_SYSTEM.md](https://github.com/0xDEADCA7/Bitrix-UI/blob/main/DESIGN_SYSTEM.md) of the original. Take sizes and colors from there, do not guess them. [ARCHITECTURE.md](ARCHITECTURE.md) lists what is different on Android.
- Do not add Material. Take colors from `Bitrix.tokens`.
- Mix colors with `mix`, not with `lerp` from Compose, which gives other shades.
- `plate` and `ring` from `Paint.kt` draw feedback and focus. Do not write your own.
- Set the height of components with text through `heightIn(min = ...)`: text on a phone can be large.
- A new component needs its code, a place in `Gallery.kt`, a behavior test and a row in `README.md` and `README.ru.md`.
- Before a commit run `./gradlew testDebugUnitTest lintDebug :showcase:assembleDebug`, then look at the pictures in `showcase/build`. If the look has changed, update them in `docs`.
- Write commits, comments and docs in English. Commits follow Conventional Commits, one type per commit. Keep comments short and explain why.
