# Спринт 2 — Сетевая библиотека NetLib

## Состав папки (готово к запуску)
- `NetLib/` — независимая Android-библиотека (`com.fnch.netlib:netlib:1.0.0`) со всеми 27 эндпоинтами API, `OkHttpNetworkClient`, `TokenInterceptor`, `ErrorHandler`, `ResponseParser`, фабрикой `NetLibClientFactory` и интеграционными тестами `NetLibIntegrationTest` на `MockWebServer`.

## Как проверить в Android Studio Panda 2
1. Откройте папку `Sprint-2/NetLib` через **File → Open**.
2. Выполните сборку `:netlib:assembleDebug` или запустите тесты `NetLibIntegrationTest`.
