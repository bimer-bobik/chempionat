# Инструкция по сборке и публикации HR Connect в MadStore (Спринт 8)

## 1. Сборка APK
В каталоге `HRConnect` выполните команду (Android Studio Panda 2 / JDK 17+):
```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease
```
Собранные артефакты:
- Debug APK: `HRConnect/app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `HRConnect/app/build/outputs/apk/release/app-release-unsigned.apk`

## 2. Метаданные карточки приложения для MadStore
- **Название:** HR Connect
- **Пакет (applicationId):** `com.fnch.hrconnect`
- **Версия:** `1.0.0` (`versionCode = 1`)
- **Минимальная версия Android:** Android 14.0 (`minSdk = 34`)
- **Целевая версия Android:** `targetSdk = 37`
- **Ориентация экрана:** Портретная (`portrait`)
- **Категория:** Бизнес / HR-инструменты
- **Описание:** Мобильное приложение для рекрутеров и сорсеров: управление вакансиями, база соискателей с обновлением фото, HR-доска кандидатов с фильтрами и локальный AI-помощник на устройстве.

## 3. Чек-лист перед публикацией
- [x] `UIKit` и `NetLib` подключены как независимые библиотеки (`includeBuild`)
- [x] Проверена сборка `:app:assembleDebug` без ошибок
- [x] Сохранены все feature-ветки Git (`registration-screen`, `auth-screen`, `vacancies-screens`, `candidates-screens`, `hr-board-screens`, `report`) и влиты в `main`
- [x] Подготовлена техническая презентация для разработчиков (`docs/HRConnect_Developer_Presentation.md`)
- [x] `local.properties` не включён в репозиторий и автоматически синхронизируется с `../UIKit` и `../NetLib` на любом ПК
