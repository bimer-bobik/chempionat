# Спринт 3 — Clean Architecture, экран «Регистрация» и TDD (Модуль Е)

## Что реализовано
Создано приложение `HRConnect` с подключением `UIKit` и `NetLib`, слоями `domain / data / presentation / common`, экраном регистрации, 7 TDD-тестами (`RED -> GREEN -> REFACTOR`) и логированием жизненного цикла `MainActivity`.

## Что добавлено / изменено в `HRConnect` в этом спринте (ветка `registration-screen`)
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/MainActivity.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/common/AppConfig.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/common/AppLogger.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/repository/NetLibRegistrationRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/model/UserModels.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/repository/RegistrationRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/usecase/RegisterUseCase.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/validation/RegistrationValidator.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/common/BrandHeader.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/AppRoute.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/HrConnectApp.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/registration/RegistrationController.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/registration/RegistrationScreen.kt`
- **Добавлен:** `app/src/test/java/com/fnch/hrconnect/RegistrationTddTest.kt`

## Состав папки (накопительно со всеми предыдущими спринтами, готово к запуску)
- `UIKit/` — библиотека дизайн-системы
- `StoryBook/` — демо-приложение UIKit
- `NetLib/` — сетевая библиотека
- `HRConnect/` — приложение на точном состоянии `Sprint-3` (содержит всё из предыдущих спринтов + новые и обновлённые файлы ветки `registration-screen`)

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-3/HRConnect` через **File → Open**.
2. `settings.gradle.kts` автоматически пробросит ваш `local.properties` в `../UIKit` и `../NetLib`.
3. Нажмите **Run** (`:app`).
