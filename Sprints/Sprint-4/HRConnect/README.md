# HR Connect

Мобильное Android-приложение для HR-менеджеров (рекрутеров и сорсеров) по конкурсному заданию ФНЧ 2026 (Спринты 1–5).

## Архитектура
Проект построен по принципам Clean Architecture (слои `domain`, `data`, `presentation`, `common`) с подключением независимых библиотек через Gradle composite build:
- `../UIKit` (`com.fnch.uikit:uikit:1.0.0`) — дизайн-система (цвета, типографика, компоненты UIKit).
- `../NetLib` (`com.fnch.netlib:netlib:1.0.0`) — сетевой слой для работы с API (27 эндпоинтов, обработка ошибок, токен).

## Среда сборки
- Android Studio **Panda 2** (`2026.2.2`)
- AGP `9.5.3`, Gradle `9.6.0`, Kotlin `2.2.10`
- `compileSdk = 37`, `targetSdk = 37`, `minSdk = 34`

## Переносимость между ПК
`settings.gradle.kts` автоматически копирует локальный `local.properties` (с путём к Android SDK на текущем ПК) в `../UIKit` и `../NetLib`, чтобы проект открывался на любом компьютере без ошибки `SDK location not found`.
