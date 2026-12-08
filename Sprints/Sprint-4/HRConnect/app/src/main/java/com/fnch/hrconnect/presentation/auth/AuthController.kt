package com.fnch.hrconnect.presentation.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.AuthResult
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.usecase.LoginUseCase

/**
 * Описание назначения класса: Состояние UI экрана авторизации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class AuthUiState(
    val login: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,
    val loginError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val authenticatedProfile: UserProfile? = null,
)

/**
 * Описание назначения класса: Контроллер (ViewModel) экрана авторизации (Спринт 4).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class AuthController(
    private val loginUseCase: LoginUseCase,
) {

    var state: AuthUiState by mutableStateOf(AuthUiState())
        private set

    fun onLoginChanged(value: String) {
        state = state.copy(login = value, loginError = null, generalError = null)
    }

    fun onPasswordChanged(value: String) {
        state = state.copy(password = value, passwordError = null, generalError = null)
    }

    fun onRememberMeChanged(checked: Boolean) {
        state = state.copy(rememberMe = checked)
    }

    /**
     * Выполняет проверку полей при нажатии на активную кнопку «Войти» и запускает авторизацию.
     */
    fun submit() {
        AppLogger.info("AuthScreen", "Нажата кнопка «Войти»", "login=${state.login}, remember=${state.rememberMe}")
        val loginErr = if (state.login.trim().isEmpty()) "Введите логин (email)" else null
        val pwdErr = if (state.password.isEmpty()) "Введите пароль" else null
        if (loginErr != null || pwdErr != null) {
            state = state.copy(loginError = loginErr, passwordError = pwdErr)
            return
        }

        state = state.copy(isLoading = true, generalError = null)
        when (val result = loginUseCase(state.login, state.password, state.rememberMe)) {
            is AuthResult.Success -> {
                state = state.copy(isLoading = false, authenticatedProfile = result.profile)
            }
            is AuthResult.InvalidCredentials -> {
                state = state.copy(isLoading = false, generalError = result.message)
            }
            is AuthResult.Error -> {
                state = state.copy(isLoading = false, generalError = result.message)
            }
        }
    }

    /**
     * Сбрасывает одноразовый результат успешного входа после перехода.
     */
    fun consumeAuthSuccess() {
        if (state.authenticatedProfile != null) {
            state = state.copy(authenticatedProfile = null)
        }
    }
}
