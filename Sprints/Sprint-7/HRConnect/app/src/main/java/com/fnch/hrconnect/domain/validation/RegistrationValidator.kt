package com.fnch.hrconnect.domain.validation

import com.fnch.hrconnect.domain.model.RegistrationForm

/**
 * Описание назначения класса: Валидатор полей формы регистрации согласно требованиям ТЗ.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class RegistrationValidator {

    companion object {
        private const val MIN_PASSWORD_LENGTH = 8
        private val EMAIL_REGEX = Regex("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$")

        const val ERROR_EMPTY_FIRST_NAME = "Введите имя"
        const val ERROR_EMPTY_LAST_NAME = "Введите фамилию"
        const val ERROR_INVALID_EMAIL = "Некорректный email (пример: name@domain.ru)"
        const val ERROR_SHORT_PASSWORD = "Пароль должен содержать минимум 8 символов"
        const val ERROR_PASSWORD_MISMATCH = "Пароли не совпадают"
        const val ERROR_TERMS_NOT_ACCEPTED = "Необходимо принять условия использования"
    }

    /**
     * Проверяет email по шаблону name@domain.ru (только строчные латинские буквы, цифры и спецсимволы).
     */
    fun isEmailValid(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    /**
     * Проверяет минимальную длину пароля (8 символов).
     */
    fun isPasswordValid(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    /**
     * Проверяет совпадение пароля и его подтверждения.
     */
    fun isConfirmPasswordValid(password: String, confirmPassword: String): Boolean =
        confirmPassword.isNotEmpty() && password == confirmPassword

    /**
     * Возвращает текст ошибки для поля «Имя» или null при корректном вводе.
     */
    fun validateFirstName(value: String): String? =
        if (value.trim().isEmpty()) ERROR_EMPTY_FIRST_NAME else null

    /**
     * Возвращает текст ошибки для поля «Фамилия» или null при корректном вводе.
     */
    fun validateLastName(value: String): String? =
        if (value.trim().isEmpty()) ERROR_EMPTY_LAST_NAME else null

    /**
     * Возвращает текст ошибки для поля «Email» или null при корректном вводе.
     */
    fun validateEmail(value: String): String? =
        if (!isEmailValid(value)) ERROR_INVALID_EMAIL else null

    /**
     * Возвращает текст ошибки для поля «Пароль» или null при корректном вводе.
     */
    fun validatePassword(value: String): String? =
        if (!isPasswordValid(value)) ERROR_SHORT_PASSWORD else null

    /**
     * Возвращает текст ошибки для поля «Подтверждение пароля» или null при совпадении.
     */
    fun validateConfirmPassword(password: String, confirmPassword: String): String? =
        if (!isConfirmPasswordValid(password, confirmPassword)) ERROR_PASSWORD_MISMATCH else null

    /**
     * Возвращает первую найденную ошибку валидации всей формы или null, если форма корректна.
     */
    fun validateForm(form: RegistrationForm): String? =
        validateFirstName(form.firstName)
            ?: validateLastName(form.lastName)
            ?: validateEmail(form.email)
            ?: validatePassword(form.password)
            ?: validateConfirmPassword(form.password, form.confirmPassword)
            ?: if (!form.acceptedTerms) ERROR_TERMS_NOT_ACCEPTED else null

    /**
     * Проверяет готовность всей формы к отправке.
     */
    fun isFormValid(form: RegistrationForm): Boolean = validateForm(form) == null
}
