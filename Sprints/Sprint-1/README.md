# Спринт 1 — UIKit и StoryBook

## Состав папки (готово к запуску)
- `UIKit/` — библиотека дизайн-системы (`com.fnch.uikit:uikit:1.0.0`): цвета, типографика Inter, размеры, компоненты `HrButton`, `HrInput`, `HrTextArea`, `HrSelect`, `HrCheckbox`, `HrAvatar`, `HrListCard`, `HrStatusBadge`, `HrPagination`, `HrBottomBar`, `HrTopAppBar`, `HrStepProgressBar`, `HrSnackbar`.
- `StoryBook/` — демонстрационное Android-приложение со всеми состояниями всех компонентов UIKit.

## Как запустить в Android Studio Panda 2
1. Откройте папку `Sprint-1/StoryBook` через **File → Open**.
2. Android Studio создаст `local.properties` с путём к вашему SDK, а `settings.gradle.kts` автоматически скопирует его в `../UIKit/local.properties`.
3. Нажмите **Run** (`:app`).
