package com.fnch.hrconnect.domain.model

/**
 * Описание назначения класса: Модели состояния сессии и результата авторизации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class UserSession(
    val token: String,
    val profile: UserProfile,
    val rememberMe: Boolean,
    val lastRouteKey: String,
)

/**
 * Описание назначения класса: Типизированный результат операции авторизации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
sealed class AuthResult {
    data class Success(val token: String, val profile: UserProfile) : AuthResult()
    data class InvalidCredentials(val message: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
