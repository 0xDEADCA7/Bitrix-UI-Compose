# Правила для ИИ-агентов

- Стиль задаёт [DESIGN_SYSTEM.md](https://github.com/0xDEADCA7/Bitrix-UI/blob/main/DESIGN_SYSTEM.md) оригинала. Размеры и цвета бери оттуда, а не на глаз. Отличия Android записаны в [ARCHITECTURE.md](ARCHITECTURE.md).
- Material не подключай. Цвета бери из `Bitrix.tokens`.
- Цвета смешивай через `mix`, а не через `lerp` из Compose: он даёт другие оттенки.
- Отклик и фокус рисуют `plate` и `ring` из `Paint.kt`, своих не пиши.
- Высоту компонентов с текстом задавай через `heightIn(min = ...)`: шрифт на телефоне бывает крупным.
- Новый компонент: код, место в витрине `Gallery.kt`, тест поведения, строки в `README.md` и `README.ru.md`.
- Перед коммитом: `./gradlew testDebugUnitTest lintDebug :showcase:assembleDebug`, затем посмотри картинки в `showcase/build`. Если вид изменился, обнови их в `docs`.
- Коммиты на английском, по Conventional Commits, один тип на коммит. Комментарии в коде на русском, коротко и о причинах.
