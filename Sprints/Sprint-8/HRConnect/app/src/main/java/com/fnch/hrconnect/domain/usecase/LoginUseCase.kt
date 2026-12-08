package com.fnch.hrconnect.domain.usecase

import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.AuthResult
import com.fnch.hrconnect.domain.model.UserSession
import com.fnch.hrconnect.domain.repository.AuthRepository
import com.fnch.hrconnect.domain.repository.ISessionStorage

/**
 * Описание назначения класса: Сценарий использования (UseCase) входа пользователя с сохранением сессии.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class LoginUseCase(
    private val authRepository: AuthRepository,
    private val sessionStorage: ISessionStorage,
) {

    /**
     * Выполняет авторизацию и при включённом флаге «Запомнить» сохраняет сессию в хранилище.
     */
    operator fun invoke(email: String, password: String, rememberMe: Boolean): AuthResult {
        AppLogger.info("LoginUseCase", "Попытка авторизации", "email=$email, rememberMe=$rememberMe")
        val result = authRepository.login(email.trim(), password)
        if (result is AuthResult.Success) {
            val savedRoute = sessionStorage.getLastRoute() ?: "hr_board"
            if (rememberMe) {
                sessionStorage.saveSession(
                    UserSession(
                        token = result.token,
                        profile = result.profile,
                        rememberMe = true,
                        lastRouteKey = savedRoute,
                    ),
                )
            } else {
                sessionStorage.clearSession()
            }
        }
        return result
    }
}
