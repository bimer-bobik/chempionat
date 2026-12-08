# Спринт 6 — Экран «Соискатели. Главная» и замена фото с камеры/галереи (Модуль Д)

## Что реализовано
Добавлен экран «Соискатели. Главная» с поиском по всей карточке по кнопке «Готово», пагинацией по 50 и кнопкой «Загрузить ещё», копированием телефона в буфер обмена и обновлением фото профиля соискателя из галереи или камеры.

## Что добавлено / изменено в `HRConnect` в этом спринте (ветка `candidates-screens`)
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/repository/NetLibApplicantRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/model/ApplicantModels.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/repository/ApplicantRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/applicants/ApplicantsController.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/applicants/ApplicantsMainScreen.kt`
- **Изменён:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/HrConnectApp.kt`

## Состав папки (накопительно со всеми предыдущими спринтами, готово к запуску)
- `UIKit/` — библиотека дизайн-системы
- `StoryBook/` — демо-приложение UIKit
- `NetLib/` — сетевая библиотека
- `HRConnect/` — приложение на точном состоянии `Sprint-6` (содержит всё из предыдущих спринтов + новые и обновлённые файлы ветки `candidates-screens`)

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-6/HRConnect` через **File → Open**.
2. `settings.gradle.kts` автоматически пробросит ваш `local.properties` в `../UIKit` и `../NetLib`.
3. Нажмите **Run** (`:app`).
