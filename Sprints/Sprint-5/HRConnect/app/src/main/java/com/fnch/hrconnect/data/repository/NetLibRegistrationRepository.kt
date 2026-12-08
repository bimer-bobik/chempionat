package com.fnch.hrconnect.data.repository

import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.RegistrationForm
import com.fnch.hrconnect.domain.model.RegistrationResult
import com.fnch.hrconnect.domain.repository.RegistrationRepository
import com.fnch.netlib.clients.IAuthClient
import com.fnch.netlib.core.NetworkError
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.models.RegisterRequestDto

/**
 * Описание назначения класса: Репозиторий регистрации пользователей поверх NetLib (IAuthClient).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibRegistrationRepository(
    private val authClient: IAuthClient,
) : RegistrationRepository {

    override fun register(form: RegistrationForm): RegistrationResult {
        return try {
            val dto = RegisterRequestDto(
                firstName = form.firstName.trim(),
                lastName = form.lastName.trim(),
                email = form.email.trim(),
                password = form.password,
                confirmPassword = form.confirmPassword,
            )
            when (val response = authClient.register(dto)) {
                is NetworkResult.Success -> {
                    AppLogger.info("RegistrationRepository", "Регистрация успешна", form.email)
                    RegistrationResult.Success
                }
                is NetworkResult.Error -> mapNetworkError(response.error)
            }
        } catch (ex: Exception) {
            AppLogger.error("RegistrationRepository", "Ошибка регистрации", ex.message.orEmpty(), ex)
            RegistrationResult.Error("Не удалось выполнить регистрацию: ${ex.message ?: "неизвестная ошибка"}")
        }
    }

    private fun mapNetworkError(error: NetworkError): RegistrationResult {
        AppLogger.error("RegistrationRepository", "Сетевой ответ с ошибкой", error.message)
        return when (error) {
            is NetworkError.Conflict -> RegistrationResult.Conflict("Пользователь с таким email уже зарегистрирован")
            is NetworkError.NoInternet -> RegistrationResult.Error("Отсутствует подключение к интернету")
            is NetworkError.Timeout -> RegistrationResult.Error("Превышено время ожидания сервера")
            else -> RegistrationResult.Error(error.message)
        }
    }
}
