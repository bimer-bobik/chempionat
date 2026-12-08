package com.fnch.hrconnect.presentation.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.presentation.common.HrConnectBrandHeader
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.checkbox.HrCheckbox
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Экран авторизации пользователя (Спринт 4, макет Figma Authorization).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun AuthScreen(
    controller: AuthController,
    onAuthSuccess: (UserProfile) -> Unit,
    onNavigateToRegistration: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val uiState = controller.state
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showRecoveryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.authenticatedProfile) {
        val profile = uiState.authenticatedProfile
        if (profile != null) {
            AppLogger.info("AuthScreen", "Авторизация пройдена, переход на Post-Login Loading", profile.email)
            controller.consumeAuthSuccess()
            onAuthSuccess(profile)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.white)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimens.spaceLg, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        HrConnectBrandHeader(
            title = "Вход в систему",
            subtitle = "Введите учётные данные для доступа к HR Connect",
        )

        Spacer(modifier = Modifier.height(28.dp))

        if (!uiState.generalError.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(dimens.radiusMd))
                    .background(colors.error.copy(alpha = 0.10f))
                    .padding(dimens.spaceMd),
            ) {
                Text(
                    text = uiState.generalError,
                    style = typography.bodySmall.copy(color = colors.error),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        HrInput(
            value = uiState.login,
            onValueChange = controller::onLoginChanged,
            label = "Логин *",
            placeholder = "name@domain.ru",
            errorText = uiState.loginError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        Spacer(modifier = Modifier.height(14.dp))

        HrInput(
            value = uiState.password,
            onValueChange = controller::onPasswordChanged,
            label = "Пароль *",
            placeholder = "Введите пароль",
            isPassword = true,
            errorText = uiState.passwordError,
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HrCheckbox(
                checked = uiState.rememberMe,
                onCheckedChange = controller::onRememberMeChanged,
                label = "Запомнить",
            )
            Text(
                text = "Забыли пароль?",
                style = typography.bodySmall.copy(
                    color = colors.primary,
                    textDecoration = TextDecoration.Underline,
                ),
                modifier = Modifier.clickable {
                    AppLogger.info("AuthScreen", "Нажата ссылка «Забыли пароль?»")
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PASSWORD_RECOVERY_URL))
                        context.startActivity(intent)
                    } catch (ex: Exception) {
                        AppLogger.error("AuthScreen", "Не удалось открыть браузер для восстановления пароля", ex.message.orEmpty(), ex)
                        showRecoveryDialog = true
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        HrButton(
            text = "Войти",
            onClick = {
                scope.launch(Dispatchers.IO) {
                    controller.submit()
                }
            },
            variant = HrButtonVariant.PRIMARY,
            enabled = true,
            isLoading = uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Нет аккаунта? ",
                style = typography.bodySmall.copy(color = colors.secondary),
            )
            Text(
                text = "Зарегистрироваться?",
                style = typography.bodySmall.copy(
                    color = colors.primary,
                    textDecoration = TextDecoration.Underline,
                ),
                modifier = Modifier.clickable {
                    AppLogger.info("AuthScreen", "Переход на экран регистрации")
                    onNavigateToRegistration()
                },
            )
        }
    }

    if (showRecoveryDialog) {
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            title = { Text("Восстановление пароля", style = typography.subheader) },
            text = {
                Text(
                    text = "Для сброса пароля обратитесь к администратору HR Connect или перейдите по ссылке ${AppConfig.PASSWORD_RECOVERY_URL}",
                    style = typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { showRecoveryDialog = false }) {
                    Text("Понятно", color = colors.primary)
                }
            },
        )
    }
}
