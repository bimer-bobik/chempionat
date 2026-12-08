# Техническая презентация HR Connect (для разработчиков)

> Модуль Ж — Спринт 8 (ФНЧ 2026, Индивидуальный формат)

---

## Слайд 1. Обзор решения и модульная структура
Система **HR Connect** разделена на три независимых Gradle-проекта с собственными Git-репозиториями, соединённых через **Gradle Composite Build** (`includeBuild`):

1. **`UIKit`** (`com.fnch.uikit:uikit:1.0.0`) — изолированная дизайн-система на Jetpack Compose (токены `HrColors`, `HrTypography`, `HrDimens`, встроенный шрифт Inter, компоненты `HrButton`, `HrInput`, `HrSelect`, `HrCheckbox`, `HrAvatar`, `HrListCard`, `HrPagination`, `HrBottomBar`, `HrTopAppBar`, `HrStepProgressBar`, `HrSnackbar`).
2. **`NetLib`** (`com.fnch.netlib:netlib:1.0.0`) — изолированный сетевой слой (27 эндпоинтов, `OkHttpNetworkClient`, `TokenInterceptor`, `ErrorHandler`, `ResponseParser`, `NetLibClientFactory`, интеграционные тесты на `MockWebServer`).
3. **`HRConnect`** (`com.fnch.hrconnect`) — основное мобильное приложение Android (Kotlin, Jetpack Compose, `minSdk = 34`, `compileSdk = 37`, Android Studio Panda 2).

---

## Слайд 2. Архитектура приложения (Clean Architecture + MVVM/Controller)

```mermaid
flowchart TB
    P["PRESENTATION (Compose UI + Controllers + UiState)"]
    D["DOMAIN (Models, Validators, UseCases, Repository Interfaces)"]
    DA["DATA (NetLib Repositories, SharedPrefsSessionStorage, OnDeviceAiAssistantEngine)"]
    U["UIKit (Design System)"]
    N["NetLib (IAuthClient, IVacancyClient, IApplicantClient, IHiringDictionaryClient, ICandidateCardClient)"]

    P --> D
    P --> U
    DA --> D
    DA --> N
```

- **Domain** не зависит ни от Android UI, ни от конкретной реализации сети (Dependency Inversion).
- **Data** реализует интерфейсы Domain поверх абстракций `NetLib` (`IAuthClient`, `IVacancyClient`, `IApplicantClient`, `IHiringDictionaryClient`, `ICandidateCardClient`). Замена `NetLib` на другую библиотеку не затрагивает Presentation и Domain.
- **Presentation** разделяет состояние (`*UiState`), логику экранов (`*Controller`) и отображение (`*Screen`).

---

## Слайд 3. Схема классов `UIKit`

```mermaid
classDiagram
    class HrTheme {
        +HrColors colors
        +HrTypography typography
        +HrDimens dimens
    }
    class HrButton {
        +HrButtonVariant variant
        +Boolean enabled
        +Boolean isLoading
    }
    class HrInput {
        +String value
        +String errorText
        +Boolean isPassword
        +Boolean isSearch
    }
    class HrSelect {
        +List~HrSelectOption~ options
        +HrSelectOption selectedOption
    }
    class HrBottomBar {
        +HrBottomTab selectedTab
    }
    class HrPagination {
        +Int currentPage
        +Int totalPages
    }
    HrTheme --> HrButton
    HrTheme --> HrInput
    HrTheme --> HrSelect
    HrTheme --> HrBottomBar
    HrTheme --> HrPagination
```

---

## Слайд 4. Схема классов `NetLib`

```mermaid
classDiagram
    class IHttpClient {
        <<interface>>
        +execute(HttpRequest) HttpResponse
        +uploadMultipart(String, List~MultipartFilePart~) HttpResponse
    }
    class OkHttpNetworkClient
    class BaseNetClient
    class IAuthClient { <<interface>> }
    class IVacancyClient { <<interface>> }
    class IApplicantClient { <<interface>> }
    class IHiringDictionaryClient { <<interface>> }
    class ICandidateCardClient { <<interface>> }
    class NetLibClientFactory {
        +IAuthClient authClient
        +IVacancyClient vacancyClient
        +IApplicantClient applicantClient
        +IHiringDictionaryClient dictionaryClient
        +ICandidateCardClient candidateCardClient
    }

    IHttpClient <|.. OkHttpNetworkClient
    BaseNetClient --> IHttpClient
    BaseNetClient <|-- AuthClient
    BaseNetClient <|-- VacancyClient
    BaseNetClient <|-- ApplicantClient
    BaseNetClient <|-- HiringDictionaryClient
    BaseNetClient <|-- CandidateCardClient
    IAuthClient <|.. AuthClient
    IVacancyClient <|.. VacancyClient
    IApplicantClient <|.. ApplicantClient
    IHiringDictionaryClient <|.. HiringDictionaryClient
    ICandidateCardClient <|.. CandidateCardClient
    NetLibClientFactory --> IAuthClient
    NetLibClientFactory --> IVacancyClient
    NetLibClientFactory --> IApplicantClient
    NetLibClientFactory --> IHiringDictionaryClient
    NetLibClientFactory --> ICandidateCardClient
```

---

## Слайд 5. Схема классов основного приложения `HRConnect`

```mermaid
classDiagram
    class MainActivity
    class HrConnectApp
    class RegistrationController
    class AuthController
    class VacanciesController
    class ApplicantsController
    class HrBoardController
    class IOnDeviceAiEngine { <<interface>> }
    class OnDeviceAiAssistantEngine
    class ISessionStorage { <<interface>> }
    class SharedPrefsSessionStorage

    MainActivity --> HrConnectApp
    HrConnectApp --> RegistrationController
    HrConnectApp --> AuthController
    HrConnectApp --> VacanciesController
    HrConnectApp --> ApplicantsController
    HrConnectApp --> HrBoardController
    HrConnectApp --> IOnDeviceAiEngine
    IOnDeviceAiEngine <|.. OnDeviceAiAssistantEngine
    ISessionStorage <|.. SharedPrefsSessionStorage
```

---

## Слайд 6. Принципы SOLID, DRY, TDD и логирование
- **SOLID:**
  - *SRP*: отдельные валидаторы (`RegistrationValidator`, `VacancyFormValidator`), контроллеры экранов, репозитории, парсер и обработчик ошибок.
  - *ISP*: 5 узких клиентских интерфейсов в `NetLib`.
  - *DIP*: репозитории и AI-помощник зависят от интерфейсов (`IAuthClient`, `IOnDeviceAiEngine`, `ISessionStorage`).
- **DRY:** единая тема `HrTheme`, `AppConfig`, `AppLogger`, `BaseNetClient`, переиспользование `VacancyFormScreen` для создания и редактирования.
- **TDD (Модуль Е):** экран регистрации разработан в цикле `RED → GREEN → REFACTOR` с 7 обязательными unit-тестами (`RegistrationTddTest`).
- **Логирование:** единый формат `[Тег_компонента]: Событие — Детали` (`DEBUG` / `INFO` / `ERROR`), покрывающий жизненный цикл `MainActivity`, сетевые вызовы, хранилище, нажатия кнопок и все `try-catch`.

---

## Слайд 7. Выбор библиотек и отказ от избыточных зависимостей
| Библиотека / инструмент | Где используется | Почему выбрана |
|---|---|---|
| **Jetpack Compose + Material 3** | `UIKit`, `StoryBook`, `HRConnect` | Декларативный UI, строгое соответствие дизайн-токенам Figma |
| **OkHttp 4.12.0 + MockWebServer** | `NetLib` | Надёжный HTTP-клиент, интерсепторы токена, тестирование всех 27 эндпоинтов без внешнего сервера |
| **Gson 2.11.0** | `NetLib` | Лёгкая сериализация/десериализация DTO без кодогенерации KSP/kapt |
| **JUnit 4.13.2** | `UIKit`, `NetLib`, `HRConnect` | Стандарт модульного и интеграционного тестирования |

**От чего сознательно отказались:**
- **Hilt / Dagger / KSP** — не добавлялись, чтобы не замедлять сборку и не создавать лишний boilerplate на небольшом графе зависимостей; ручной DI в `HrConnectApp` прозрачен и легко тестируется.
- **Retrofit** — не использовался, т.к. `NetLib` по заданию требует явного разделения `IHttpClient`, `ResponseParser`, `ErrorHandler` и `TokenInterceptor`.
- **Сторонние облачные AI SDK** — не использовались, так как по Модулю Д AI-помощник обязан работать локально на устройстве (on-device inference без сетевых запросов).
