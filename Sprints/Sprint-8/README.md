# Спринт 8 — Техническая презентация для разработчиков и публикация в MadStore (Модуль Ж)

## Что реализовано
Добавлены техническая презентация для разработчиков с Mermaid-диаграммами классов и архитектуры (`docs/HRConnect_Developer_Presentation.md`) и инструкция сборки/публикации в MadStore (`docs/MadStore_Release_Guide.md`).

## Что добавлено / изменено в `HRConnect` в этом спринте (ветка `report`)
- **Добавлен:** `docs/HRConnect_Developer_Presentation.md`
- **Добавлен:** `docs/MadStore_Release_Guide.md`

## Состав папки (накопительно со всеми предыдущими спринтами, готово к запуску)
- `UIKit/` — библиотека дизайн-системы
- `StoryBook/` — демо-приложение UIKit
- `NetLib/` — сетевая библиотека
- `HRConnect/` — приложение на точном состоянии `Sprint-8` (содержит всё из предыдущих спринтов + новые и обновлённые файлы ветки `report`)

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-8/HRConnect` через **File → Open**.
2. `settings.gradle.kts` автоматически пробросит ваш `local.properties` в `../UIKit` и `../NetLib`.
3. Нажмите **Run** (`:app`).
