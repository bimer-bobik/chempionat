package com.fnch.netlib.core

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Описание назначения класса: Централизованный обработчик сетевых и HTTP-ошибок (DRY).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
object ErrorHandler {
    /**
     * Преобразует исключение транспорта в типизированный NetworkError.
     *
     * @param throwable Перехваченное исключение.
     * @return Соответствующий объект NetworkError.
     */
    fun mapException(throwable: Throwable): NetworkError = when (throwable) {
        is SocketTimeoutException -> NetworkError.Timeout()
        is UnknownHostException -> NetworkError.NoInternet()
        is IOException -> NetworkError.NoInternet(throwable.message ?: "Ошибка соединения с сетью")
        is JsonSyntaxException -> NetworkError.SerializationError()
        else -> NetworkError.Unknown(throwable.message ?: "Неизвестная ошибка")
    }

    /**
     * Преобразует HTTP-код ответа в типизированный NetworkError.
     *
     * @param code Код статуса HTTP.
     * @param body Тело ответа сервера.
     * @return Соответствующий объект NetworkError.
     */
    fun mapHttpError(code: Int, body: String): NetworkError {
        val detail = body.takeIf { it.isNotBlank() }
        return when (code) {
            401 -> NetworkError.Unauthorized(detail ?: "Неверный логин или истекла сессия")
            403 -> NetworkError.Forbidden(detail ?: "Недостаточно прав доступа")
            404 -> NetworkError.NotFound(detail ?: "Запрашиваемый объект не найден")
            409 -> NetworkError.Conflict(detail ?: "Пользователь или объект уже существует")
            422, 400 -> NetworkError.Validation(detail ?: "Некорректные данные запроса")
            in 500..599 -> NetworkError.ServerError(code, detail ?: "Внутренняя ошибка сервера ($code)")
            else -> NetworkError.Unknown(detail ?: "HTTP ошибка $code", code)
        }
    }
}

/**
 * Описание назначения класса: Единый парсер ответов сервера и JSON-сериализатор (DRY).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class ResponseParser(val gson: Gson = Gson()) {
    /**
     * Разбирает HTTP-ответ и преобразует JSON в целевой тип [clazz].
     */
    fun <T> parse(response: HttpResponse, clazz: Class<T>): NetworkResult<T> {
        if (response.code !in 200..299) {
            val err = ErrorHandler.mapHttpError(response.code, response.bodyString())
            NetLogger.error("ResponseParser", "HTTP ошибка", "code=${response.code}, msg=${err.message}")
            return NetworkResult.Error(err)
        }
        return try {
            @Suppress("UNCHECKED_CAST")
            if (clazz == Unit::class.java) {
                NetworkResult.Success(Unit as T)
            } else if (clazz == ByteArray::class.java) {
                NetworkResult.Success(response.bodyBytes as T)
            } else {
                val parsed = gson.fromJson(response.bodyString(), clazz)
                NetworkResult.Success(parsed)
            }
        } catch (ex: Exception) {
            NetLogger.error("ResponseParser", "Ошибка парсинга JSON", ex.message.orEmpty(), ex)
            NetworkResult.Error(NetworkError.SerializationError(ex.message ?: "Ошибка разбора JSON"))
        }
    }
}
