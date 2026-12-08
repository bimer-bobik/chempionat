package com.fnch.hrconnect.presentation.registration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.RegistrationForm
import com.fnch.hrconnect.domain.model.RegistrationResult
import com.fnch.hrconnect.domain.usecase.RegisterUseCase
import com.fnch.hrconnect.domain.validation.RegistrationValidator

/**
 * Описание назначения класса: Состояние UI экрана регистрации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class RegistrationUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false,
    val navigateToAuth: Boolean = false,
)

/**
 * Описание назначения класса: Контроллер (ViewModel) экрана регистрации, управляющий валидацией и отправкой формы.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class RegistrationController(
    private val registerUseCase: RegisterUseCase,
    private val validator: RegistrationValidator = RegistrationValidator(),
) {

    var state: RegistrationUiState by mutableStateOf(RegistrationUiState())
        private set

    fun onFirstNameChanged(value: String) {
        val error = validator.validateFirstName(value)
        updateState(state.copy(firstName = value, firstNameError = error, generalError = null))
    }

    fun onLastNameChanged(value: String) {
        val error = validator.validateLastName(value)
        updateState(state.copy(lastName = value, lastNameError = error, generalError = null))
    }

    fun onEmailChanged(value: String) {
        val error = validator.validateEmail(value)
        updateState(state.copy(email = value, emailError = error, generalError = null))
    }

    fun onPasswordChanged(value: String) {
        val pwdError = validator.validatePassword(value)
        val confirmError = if (state.confirmPassword.isNotEmpty()) {
            validator.validateConfirmPassword(value, state.confirmPassword)
        } else {
            state.confirmPasswordError
        }
        updateState(
            state.copy(
                password = value,
                passwordError = pwdError,
                confirmPasswordError = confirmError,
                generalError = null,
            ),
        )
    }

    fun onConfirmPasswordChanged(value: String) {
        val confirmError = validator.validateConfirmPassword(state.password, value)
        updateState(state.copy(confirmPassword = value, confirmPasswordError = confirmError, generalError = null))
    }

    fun onTermsChanged(checked: Boolean) {
        updateState(state.copy(acceptedTerms = checked, generalError = null))
    }

    /**
     * Выполняет регистрацию синхронно (для Unit-тестов и фоновых потоков).
     */
    fun submit() {
        AppLogger.info("RegistrationScreen", "Нажата кнопка «Зарегистрироваться»", state.email)
        val form = toForm(state)
        state = state.copy(isLoading = true, generalError = null)
        applyRegistrationResult(registerUseCase(form))
    }

    private fun applyRegistrationResult(result: RegistrationResult) {
        val (navigate, errorMessage) = when (result) {
            is RegistrationResult.Success -> true to null
            is RegistrationResult.Conflict -> false to result.message
            is RegistrationResult.ValidationError -> false to result.message
            is RegistrationResult.Error -> false to result.message
        }
        state = state.copy(
            isLoading = false,
            navigateToAuth = navigate,
            generalError = errorMessage,
        )
    }

    /**
     * Сбрасывает одноразовый флаг перехода после навигации.
     */
    fun consumeNavigation() {
        if (state.navigateToAuth) {
            state = state.copy(navigateToAuth = false)
        }
    }

    private fun updateState(candidate: RegistrationUiState) {
        val formValid = validator.isFormValid(toForm(candidate))
        state = candidate.copy(isSubmitEnabled = formValid && !candidate.isLoading)
    }

    private fun toForm(ui: RegistrationUiState): RegistrationForm = RegistrationForm(
        firstName = ui.firstName,
        lastName = ui.lastName,
        email = ui.email,
        password = ui.password,
        confirmPassword = ui.confirmPassword,
        acceptedTerms = ui.acceptedTerms,
    )
}
