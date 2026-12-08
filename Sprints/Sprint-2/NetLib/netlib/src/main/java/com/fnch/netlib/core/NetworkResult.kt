package com.fnch.netlib.core

/**
 * Описание назначения класса: Иерархия типизированных ошибок сетевого взаимодействия и универсальный результат запроса.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
sealed class NetworkError(val message: String, val httpCode: Int? = null) {
    class NoInternet(message: String = "Отсутствует подключение к сети Интернет") : NetworkError(message)
    class Timeout(message: String = "Превышено время ожидания ответа сервера") : NetworkError(message)
    class Unauthorized(message: String = "Ошибка авторизации (401)") : NetworkError(message, 401)
    class Forbidden(message: String = "Доступ запрещён (403)") : NetworkError(message, 403)
    class NotFound(message: String = "Ресурс не найден (404)") : NetworkError(message, 404)
    class Conflict(message: String = "Конфликт данных (409)") : NetworkError(message, 409)
    class Validation(message: String = "Ошибка валидации (422)") : NetworkError(message, 422)
    class ServerError(code: Int, message: String = "Ошибка сервера ($code)") : NetworkError(message, code)
    class SerializationError(message: String = "Ошибка разбора ответа сервера") : NetworkError(message)
    class Unknown(message: String = "Неизвестная сетевая ошибка", code: Int? = null) : NetworkError(message, code)
}

/**
 * Описание назначения класса: Контейнер результата сетевого вызова (Успех или Ошибка).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val error: NetworkError) : NetworkResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    fun getOrNull(): T? = (this as? Success)?.data
    fun errorOrNull(): NetworkError? = (this as? Error)?.error
}
