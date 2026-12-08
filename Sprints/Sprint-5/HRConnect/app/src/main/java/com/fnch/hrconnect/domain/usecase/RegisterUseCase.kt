package com.fnch.hrconnect.domain.usecase

import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.RegistrationForm
import com.fnch.hrconnect.domain.model.RegistrationResult
import com.fnch.hrconnect.domain.repository.RegistrationRepository
import com.fnch.hrconnect.domain.validation.RegistrationValidator

/**
 * Описание назначения класса: Сценарий использования (UseCase) регистрации нового пользователя.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class RegisterUseCase(
    private val repository: RegistrationRepository,
    private val validator: RegistrationValidator = RegistrationValidator(),
) {

    /**
     * Выполняет валидацию формы и отправляет запрос регистрации через репозиторий.
     */
    operator fun invoke(form: RegistrationForm): RegistrationResult {
        val firstError = validator.validateForm(form)
        if (firstError != null) {
            AppLogger.debug("RegisterUseCase", "Валидация не пройдена", firstError)
            return RegistrationResult.ValidationError(firstError)
        }

        AppLogger.info("RegisterUseCase", "Отправка запроса регистрации", form.email)
        return repository.register(form)
    }
}
