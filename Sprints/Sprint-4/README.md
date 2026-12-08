# Спринт 4 — Экран «Авторизация», сохранение сессии и Post-Login Loading

## Что реализовано
Добавлены экран авторизации (`AuthScreen`), экран загрузки с бегущим прогресс-баром (`PostLoginLoadingScreen`), сохранение сессии/токена/последнего экрана (`SharedPrefsSessionStorage`) и офлайн-демо учётки `recruiter@hrconnect.ru` / `sourcer@hrconnect.ru`.

## Что добавлено / изменено в `HRConnect` в этом спринте (ветка `auth-screen`)
- **Изменён:** `app/src/main/java/com/fnch/hrconnect/MainActivity.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/repository/NetLibAuthRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/data/storage/SharedPrefsSessionStorage.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/model/AuthModels.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/repository/AuthRepository.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/domain/usecase/LoginUseCase.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/auth/AuthController.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/auth/AuthScreen.kt`
- **Добавлен:** `app/src/main/java/com/fnch/hrconnect/presentation/auth/PostLoginLoadingScreen.kt`
- **Изменён:** `app/src/main/java/com/fnch/hrconnect/presentation/navigation/HrConnectApp.kt`

## Состав папки (накопительно со всеми предыдущими спринтами, готово к запуску)
- `UIKit/` — библиотека дизайн-системы
- `StoryBook/` — демо-приложение UIKit
- `NetLib/` — сетевая библиотека
- `HRConnect/` — приложение на точном состоянии `Sprint-4` (содержит всё из предыдущих спринтов + новые и обновлённые файлы ветки `auth-screen`)

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-4/HRConnect` через **File → Open**.
2. `settings.gradle.kts` автоматически пробросит ваш `local.properties` в `../UIKit` и `../NetLib`.
3. Нажмите **Run** (`:app`).
