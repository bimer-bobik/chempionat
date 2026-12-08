# Спринт 5 — Экраны вакансий (Главная, ID, Создание, Редактирование)

## Что реализовано
Добавлены: «Вакансии. Главная» (поиск, счётчик, настройка таблицы, фильтры, пагинация по 50), «Вакансии. ID» (разделение ролей Рекрутер/Сорсер, проверка удаления при откликах/событиях), 3-шаговая форма создания/редактирования с файловым пикером, валидацией и автоподгрузкой email HR-менеджера.

## Что добавлено / изменено в `HRConnect` в этом спринте (ветка `vacancies-screens`)
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/repository/NetLibVacancyRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/model/VacancyModels.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/repository/VacancyRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/validation/VacancyFormValidator.kt`
- **Изменён:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/HrConnectApp.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/vacancies/VacanciesController.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/vacancies/VacanciesMainScreen.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/vacancies/VacancyDetailScreen.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/vacancies/VacancyFormScreen.kt`

## Состав папки (накопительно со всеми предыдущими спринтами, готово к запуску)
- `UIKit/` — библиотека дизайн-системы
- `StoryBook/` — демо-приложение UIKit
- `NetLib/` — сетевая библиотека
- `HRConnect/` — приложение на точном состоянии `Sprint-5` (содержит всё из предыдущих спринтов + новые и обновлённые файлы ветки `vacancies-screens`)

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-5/HRConnect` через **File → Open**.
2. `settings.gradle.kts` автоматически пробросит ваш `local.properties` в `../UIKit` и `../NetLib`.
3. Нажмите **Run** (`:app`).
