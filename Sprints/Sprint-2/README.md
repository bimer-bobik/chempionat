# Спринт 2 — Сетевая библиотека NetLib (+ всё из Спринта 1)

## Состав папки (готово к запуску)
- `UIKit/` — библиотека дизайн-системы (из Спринта 1)
- `StoryBook/` — демо-приложение UIKit (из Спринта 1)
- `NetLib/` — **добавлено в Спринте 2:** независимая Android-библиотека (`com.fnch.netlib:netlib:1.0.0`) со всеми 27 эндпоинтами API, `OkHttpNetworkClient`, `TokenInterceptor`, `ErrorHandler`, `ResponseParser`, фабрикой `NetLibClientFactory` и интеграционными тестами `NetLibIntegrationTest` на `MockWebServer`.

## Как проверить в Android Studio Panda 2
1. Откройте папку `Sprint-2/NetLib` (или `Sprint-2/StoryBook`) через **File → Open**.
2. Выполните сборку `:netlib:assembleDebug` или запустите тесты `NetLibIntegrationTest`.
