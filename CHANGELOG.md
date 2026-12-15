# Changelog

## [1.0.1] - 2026-12-15

### Fixed
- Голосовой ввод: исправлен парсинг (кириллические регулярки без `(?U)`).
- Удаление дефекта: дожидается ответа Supabase (`DELETE` → 204), не возвращается после перезапуска.
- Фото: `toImageModel()`, корректная загрузка в Storage, fallback на локальный путь.
- Убран двойной список при фильтрации на главном экране.
- RLS-политика `Allow delete defects`, bucket `defect-photos` Public.
- Стилизованный splash и своя иконка приложения.
- CI: Kover HTML/XML coverage, release APK по тегу.