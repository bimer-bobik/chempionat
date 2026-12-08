package com.fnch.hrconnect.domain.repository

import com.fnch.hrconnect.domain.model.RegistrationForm
import com.fnch.hrconnect.domain.model.RegistrationResult

/**
 * Описание назначения класса: Интерфейс репозитория регистрации пользователей (Clean Architecture Domain).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface RegistrationRepository {
    /**
     * Выполняет регистрацию пользователя и возвращает типизированный результат.
     */
    fun register(form: RegistrationForm): RegistrationResult
}
