# Changelog

## [1.0.3] - 2026-12-16

### Fixed
- Голосовой ввод офлайн: вместо Toast показывается модальное окно `ErrorState` с текстом «Не удалось получить данные. Проверьте соединение и попробуйте ещё раз.».
- В модальном окне добавлена кнопка «Заполнить вручную» — переход на пустую форму `NewDefect` с сохранённым фото.
- `ErrorState` поддерживает вторую кнопку (`secondaryButtonText` / `onSecondaryClick`), отображается по центру под «Повторить».
- Офлайн-создание дефекта без голоса: `insert` сохраняет в Room, отправка на сервер — в фоне, при ошибке WorkManager ставит в очередь.
- `NewDefectViewModel.saveDefect` ловит исключения и показывает сообщение вместо падения.
- `SuperStroyApplication` реализует `Configuration.Provider` с `HiltWorkerFactory`; стандартный `WorkManagerInitializer` отключён.

### Changed
- `versionCode = 4`, `versionName = "1.0.3"`

## [1.0.2] - 2026-12-16

### Fixed
- `Release APK` теперь прикладывает к GitHub Release `README.md` и `CHANGELOG.md` (исправлен регистр `Readme.md` → `README.md`).
- `Coverage`: откат `org.gradle.toolchains.foojay-resolver-convention` до `0.10.0` и чистка `pluginManagement`, чтобы CI стабильно резолвил плагин.
- `ui-tests`: `CloseDefectScreenTest` обновлён под новый конструктор `CloseDefectViewModel` (`getDefectByIdUseCase`, `savedStateHandle`).
- `README.md`: добавлены все 8 скриншотов экранов, бейджи CI/UI/Coverage/Release, QR-код на последний релиз.

### Changed
- `versionCode = 3`, `versionName = "1.0.2"`.

## [1.0.1] - 2026-12-15

### Fixed
- Голосовой ввод: исправлен парсинг (кириллические регулярки без `(?U)`).
- Удаление дефекта: дожидается ответа Supabase (`DELETE` → 204), не возвращается после перезапуска.
- Фото: `toImageModel()`, корректная загрузка в Storage, fallback на локальный путь.
- Убран двойной список при фильтрации на главном экране.
- RLS-политика `Allow delete defects`, bucket `defect-photos` Public.
- Стилизованный splash и своя иконка приложения.
- CI: Kover HTML/XML coverage, release APK по тегу.

## [1.0.0] - 2026-12-14

### Added
- Создание, редактирование, закрытие и удаление дефектов.
- Фото: камера и галерея, локальное сохранение, загрузка в Supabase Storage.
- Голосовой ввод: запись → Edge Function `recognize-speech` (Speechmatics) → локальный парсинг.
- Геолокация через `LocationManagerCompat`.
- Офлайн-хранение Room, синхронизация WorkManager.
- Material 3 UI, экраны Splash, Main, CreatePhoto, VoiceInput, NewDefect, DefectDetails, EditDefect, CloseDefect, Sync, Settings.
- CI: Android CI, Instrumented UI Tests, Backend Tests, Coverage, Release APK по тегу.