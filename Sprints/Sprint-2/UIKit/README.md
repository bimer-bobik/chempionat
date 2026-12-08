# FNCH UIKit (`com.fnch.uikit:uikit:1.0.0`)

Изолированная библиотека UI-компонентов и дизайн-токенов для мобильного HR-приложения (Android 14.0+, `minSdk = 34`, Jetpack Compose).

## Архитектура (SOLID & DRY)
- `theme/` — единый источник истины для цветов (`HrColors`), типографики (`HrTypography` со встроенным шрифтом Inter), размеров (`HrDimens`) и темы (`HrTheme`).
- `common/` — абстракция логирования (`IHrLogger`, `HrLogger`) в формате `[Тег_компонента]: Событие — Детали`.
- `components/` — переиспользуемые независимые компоненты:
  - `HrButton` (`PrimaryButton`, `SecondaryButton`, `DestructiveButton`)
  - `HrInput` (`default`, `focused`, `filled`, `error`, `disabled`, `isPassword`, `isSearch`)
  - `HrSelect` + `HrSelectBottomSheet`
  - `HrCheckbox`
  - `HrAvatar` (фото + fallback-инициалы)
  - `HrListCard` + `HrStatusBadge`
  - `HrPagination`
  - `HrBottomBar` (`HR доска`, `Соискатели`, `Вакансии`)
