# Спринт 7 — HR доска (Главная, Фильтры, Карточка, Удаление) + Локальный AI-помощник (Модуль Д)

## Что реализовано
Добавлены все экраны HR доски (поиск по ФИО, пагинация 50, мульти-фильтры с чипами и сбросом, карточка с дозапросом комментария, сменой статуса, выбором/удалением HR, удалением карточки) и локальный on-device AI-помощник (без сетевых запросов, floating-кнопка во всех разделах).

## Что добавлено / изменено в `HRConnect` в этом спринте (ветка `hr-board-screens`)
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/ai/OnDeviceAiAssistantEngine.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/repository/NetLibHrBoardRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/model/HrBoardModels.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/repository/HrBoardRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/ai/AiAssistantSheet.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/hrboard/HrBoardController.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/hrboard/HrBoardScreens.kt`
- **Изменён:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/AppRoute.kt`
- **Изменён:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/HrConnectApp.kt`

## Состав папки (накопительно со всеми предыдущими спринтами, готово к запуску)
- `UIKit/` — библиотека дизайн-системы
- `StoryBook/` — демо-приложение UIKit
- `NetLib/` — сетевая библиотека
- `HRConnect/` — приложение на точном состоянии `Sprint-7` (содержит всё из предыдущих спринтов + новые и обновлённые файлы ветки `hr-board-screens`)

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-7/HRConnect` через **File → Open**.
2. `settings.gradle.kts` автоматически пробросит ваш `local.properties` в `../UIKit` и `../NetLib`.
3. Нажмите **Run** (`:app`).
