package com.fnch.hrconnect.data.repository

import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.AuthResult
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.model.UserRole
import com.fnch.hrconnect.domain.repository.AuthRepository
import com.fnch.netlib.clients.IAuthClient
import com.fnch.netlib.core.NetworkError
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.models.AuthRequestDto

/**
 * Описание назначения класса: Репозиторий авторизации поверх NetLib (IAuthClient) с поддержкой офлайн-демо входа.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibAuthRepository(
    private val authClient: IAuthClient,
) : AuthRepository {

    override fun login(email: String, password: String): AuthResult {
        return try {
            when (val response = authClient.login(AuthRequestDto(email = email, password = password))) {
                is NetworkResult.Success -> {
                    val dto = response.data.user
                    val profile = UserProfile(
                        id = dto?.id ?: "user-1",
                        email = dto?.email ?: email,
                        firstName = dto?.firstName ?: "Анна",
                        lastName = dto?.lastName ?: "Смирнова",
                        role = UserRole.fromApi(dto?.role),
                    )
                    AppLogger.info("AuthRepository", "Авторизация успешна", profile.email)
                    AuthResult.Success(token = response.data.token, profile = profile)
                }
                is NetworkResult.Error -> mapErrorOrDemoFallback(email, password, response.error)
            }
        } catch (ex: Exception) {
            AppLogger.error("AuthRepository", "Исключение при авторизации", ex.message.orEmpty(), ex)
            AuthResult.Error("Ошибка подключения к серверу")
        }
    }

    override fun logout() {
        try {
            authClient.logout()
            AppLogger.info("AuthRepository", "Выход из учётной записи выполнен")
        } catch (ex: Exception) {
            AppLogger.error("AuthRepository", "Ошибка при выходе", ex.message.orEmpty(), ex)
        }
    }

    /**
     * Если учебный сервер недоступен (NoInternet/Timeout), позволяет войти под демо-учётными записями
     * recruiter@hrconnect.ru / sourcer@hrconnect.ru для проверки всех ролей интерфейса.
     */
    private fun mapErrorOrDemoFallback(email: String, password: String, error: NetworkError): AuthResult {
        if ((error is NetworkError.NoInternet || error is NetworkError.Timeout) && password.length >= 8) {
            val lower = email.lowercase()
            if (lower == "recruiter@hrconnect.ru" || lower == "sourcer@hrconnect.ru") {
                val role = if (lower.startsWith("sourcer")) UserRole.SOURCER else UserRole.RECRUITER
                AppLogger.info("AuthRepository", "Вход в офлайн-демо режиме", "$email (${role.displayName})")
                return AuthResult.Success(
                    token = "demo-token-${role.apiValue}",
                    profile = UserProfile(
                        id = if (role == UserRole.RECRUITER) "hr-1" else "hr-2",
                        email = lower,
                        firstName = if (role == UserRole.RECRUITER) "Анна" else "Дмитрий",
                        lastName = if (role == UserRole.RECRUITER) "Смирнова" else "Козлов",
                        role = role,
                    ),
                )
            }
        }
        AppLogger.error("AuthRepository", "Ошибка авторизации", error.message)
        return when (error) {
            is NetworkError.Unauthorized -> AuthResult.InvalidCredentials("Неверный логин или пароль")
            is NetworkError.NoInternet -> AuthResult.Error("Отсутствует подключение к интернету")
            is NetworkError.Timeout -> AuthResult.Error("Превышено время ожидания сервера")
            else -> AuthResult.Error(error.message)
        }
    }
}
