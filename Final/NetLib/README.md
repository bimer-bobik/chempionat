# FNCH NetLib (`com.fnch.netlib:netlib:1.0.0`)

Изолированная библиотека клиент-серверного взаимодействия (Спринт-2) для Android-приложения HR-системы.

## Архитектура (SOLID & DRY)
- `core/` — `NetworkConfig`, `NetworkResult`, `NetworkError`, `ErrorHandler`, `ResponseParser`, `IHttpClient` (`OkHttpNetworkClient`), `ITokenProvider` + `TokenInterceptor`, `NetLogger`.
- `models/` — DTO-модели запросов и ответов сервера.
- `clients/` — разделённые по принципу ISP интерфейсы и реализации:
  - `IAuthClient` (авторизация, регистрация, профиль по токену, выход)
  - `IVacancyClient` (CRUD вакансий, загрузка файлов, краткий список)
  - `IApplicantClient` (список соискателей, сотрудник по ID, HR-специалисты, аватар)
  - `IHiringDictionaryClient` (справочники и HR-списки)
  - `ICandidateCardClient` (операции HR-доски и карточек соискателей)
