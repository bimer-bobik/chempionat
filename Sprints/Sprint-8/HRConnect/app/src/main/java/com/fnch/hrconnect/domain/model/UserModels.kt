package com.fnch.hrconnect.domain.model

/**
 * Описание назначения класса: Доменные модели пользователя, ролей и результата регистрации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
enum class UserRole(val apiValue: String, val displayName: String) {
    RECRUITER("recruiter", "Рекрутер"),
    SOURCER("sourcer", "Сорсер");

    companion object {
        /**
         * Преобразует строковое представление роли из API в доменный тип.
         */
        fun fromApi(raw: String?): UserRole {
            return if (raw.equals("sourcer", ignoreCase = true) || raw.equals("сорсер", ignoreCase = true)) {
                SOURCER
            } else {
                RECRUITER
            }
        }
    }
}

/**
 * Описание назначения класса: Профиль авторизованного пользователя.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class UserProfile(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val role: UserRole,
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

/**
 * Описание назначения класса: Данные формы регистрации нового пользователя.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class RegistrationForm(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val confirmPassword: String,
    val acceptedTerms: Boolean,
)

/**
 * Описание назначения класса: Типизированный результат операции регистрации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
sealed class RegistrationResult {
    data object Success : RegistrationResult()
    data class ValidationError(val message: String) : RegistrationResult()
    data class Conflict(val message: String) : RegistrationResult()
    data class Error(val message: String) : RegistrationResult()
}
