# Итоговый проект HR Connect (Спринты 1–8, Android Studio Panda 2)

В этой папке собрана **финальная готовая версия** всех проектов чемпионата:
- HRConnect/ — основное Android-приложение (Спринты 3–8: Clean Architecture, Регистрация + TDD, Авторизация + сессия + Post-Login Loading, Вакансии, Соискатели + фото с камеры/галереи, HR доска + фильтры + карточка + локальный AI-помощник, документация в HRConnect/docs/).
- UIKit/ — библиотека дизайн-системы (com.fnch.uikit:uikit:1.0.0).
- StoryBook/ — демо-приложение со всеми состояниями компонентов UIKit.
- NetLib/ — сетевая библиотека (com.fnch.netlib:netlib:1.0.0, 27 эндпоинтов + интеграционные тесты).

## Как запустить на любом ПК (Android Studio Panda 2)
1. Откройте папку Final/HRConnect (или Final/StoryBook для UIKit) через **File -> Open**.
2. Android Studio автоматически создаст local.properties с путём к вашему SDK, а settings.gradle.kts сам скопирует его в ../UIKit и ../NetLib.
3. Нажмите **Run** (:app).
4. Для офлайн-входа без поднятого сервера используйте 
ecruiter@hrconnect.ru (Рекрутер) или sourcer@hrconnect.ru (Сорсер) и любой пароль от 8 символов.
