# LexaAi

**LexaAi** — Android-приложение на **Kotlin** и **Jetpack Compose** (Material 3): персональный русскоязычный ИИ-помощник для общения, написания кода и работы с голосом.

## Возможности

- **ИИ-чат со стримингом ответов** — потоковый вывод ответов в реальном времени через Firebase AI Logic с автоматическим резервным переключением между моделями и прозрачной обработкой ошибок.
- **Режим программирования** — встроенный разбор Markdown, карточки кода в стиле IDE с бейджем языка, моноширинным шрифтом **JetBrains Mono**, горизонтальной прокруткой и кнопкой копирования в одно нажатие.
- **Голосовые функции**
  - Голосовой ввод (`SpeechRecognizer`, `ru-RU`) с запросом разрешения `RECORD_AUDIO` и живым индикатором уровня звука.
  - Озвучка ответов (`TextToSpeech`, `ru-RU`) с кнопкой «Озвучить / Стоп» на каждом сообщении, автоозвучкой новых ответов и настройкой скорости речи (`0.75×–1.5×`).
  - Автоматическая очистка Markdown и блоков кода перед произнесением.
- **2 характера (параметра) ассистента**
  - **Дружелюбный** — тёплый тон, понятные примеры и поддержка.
  - **Профессиональный** — строгий инженерный стиль, точность и лучшие практики.
- **9 тем оформления** (с плавными переходами и переключателем тёмного/светлого режима):
  - Красная
  - Фиолетовая
  - Оранжевая
  - Жёлтая
  - Зелёная
  - Голубая
  - Синяя
  - Чёрная *(OLED, всегда тёмная)*
  - Разноцветная *(анимированные градиенты)*
- **Локальная история чатов** — сохранение диалогов на устройстве через **Room** и настроек через **DataStore Preferences**.

## Технологический стек

- **Язык:** Kotlin
- **UI:** Jetpack Compose, Material Design 3, Edge-to-Edge, локальные шрифты `Montserrat`, `Manrope`, `JetBrains Mono`
- **Архитектура:** MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **ИИ и защита:** Firebase AI Logic + Firebase App Check
- **Хранение данных:** Room + DataStore Preferences
- **Изображения:** Coil Compose

## Структура проекта

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Точка входа, App Check и edge-to-edge
├── data/
│   ├── ai/                          # AppCheckInit и LexaAiService (стриминг + failover)
│   ├── local/                       # Room БД, DAO, ChatRepository, SettingsDataStore
│   └── model/                       # Модели тем, характеров, настроек и сообщений
├── ui/
│   ├── LexaViewModel.kt             # Управление чатом, ИИ, настройками и голосом
│   ├── components/                  # Аватар, пузыри, карточки кода, панель ввода, шторка тем и меню
│   ├── screens/LexaChatScreen.kt    # Главный экран чата
│   ├── theme/                       # 9 цветовых тем, типографика и анимации
│   └── util/MarkdownParser.kt       # Парсер Markdown и блоков кода
└── voice/VoiceAssistant.kt          # Обёртка над TextToSpeech и SpeechRecognizer
```

## Сборка и запуск

1. Откройте проект в **Android Studio** (или синхронизируйте с GitHub через кнопку GitHub в AI Studio).
2. Убедитесь, что подключён файл `app/google-services.json` (для работы Firebase AI Logic и App Check).
3. Соберите debug-версию:

   ```bash
   ./gradlew assembleDebug
   ```

4. Готовый APK появится в `app/build/outputs/apk/debug/`.

## Релизы на GitHub

В репозиторий добавлен workflow [`.github/workflows/release.yml`](.github/workflows/release.yml), который автоматически собирает APK и публикует GitHub Release:

- **По тегу:**
  ```bash
  git tag v1.0.0
  git push origin v1.0.0
  ```
- **Вручную:** откройте вкладку **Actions → Release APK → Run workflow** в репозитории на GitHub.

### Примечание о подписи release-сборки

Для подписанной `assembleRelease` сборки настройте секреты репозитория:
- `KEYSTORE_BASE64` — keystore в формате Base64
- `STORE_PASSWORD` — пароль хранилища ключей
- `KEY_PASSWORD` — пароль ключа (алиас `upload`)

Если секреты не заданы, workflow соберёт `debug` APK и приложит его к релизу, чтобы публикация прошла без ошибок.

## Лицензия

Проект создан для личного использования и демонстрации возможностей **LexaAi**.
