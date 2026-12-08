package com.fnch.hrconnect.presentation.registration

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.presentation.common.HrConnectBrandHeader
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.checkbox.HrCheckbox
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Экран регистрации нового пользователя (Спринт 3, макет Figma Registration).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun RegistrationScreen(
    controller: RegistrationController,
    onNavigateToAuth: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val uiState = controller.state
    val scope = rememberCoroutineScope()
    var showTermsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.navigateToAuth) {
        if (uiState.navigateToAuth) {
            AppLogger.info("RegistrationScreen", "Переход на экран авторизации после успешной регистрации")
            controller.consumeNavigation()
            onNavigateToAuth()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.white)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimens.spaceLg, vertical = dimens.spaceXl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HrConnectBrandHeader(
            title = "Регистрация",
            subtitle = "Создайте учётную запись для работы в HR Connect",
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!uiState.generalError.isNullOrBlank()) {
            RegistrationErrorBanner(message = uiState.generalError)
            Spacer(modifier = Modifier.height(16.dp))
        }

        HrInput(
            value = uiState.firstName,
            onValueChange = controller::onFirstNameChanged,
            label = "Имя *",
            placeholder = "Введите имя",
            errorText = uiState.firstNameError,
        )
        Spacer(modifier = Modifier.height(12.dp))

        HrInput(
            value = uiState.lastName,
            onValueChange = controller::onLastNameChanged,
            label = "Фамилия *",
            placeholder = "Введите фамилию",
            errorText = uiState.lastNameError,
        )
        Spacer(modifier = Modifier.height(12.dp))

        HrInput(
            value = uiState.email,
            onValueChange = controller::onEmailChanged,
            label = "Email *",
            placeholder = "name@domain.ru",
            errorText = uiState.emailError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        Spacer(modifier = Modifier.height(12.dp))

        HrInput(
            value = uiState.password,
            onValueChange = controller::onPasswordChanged,
            label = "Пароль *",
            placeholder = "Минимум 8 символов",
            isPassword = true,
            errorText = uiState.passwordError,
        )
        Spacer(modifier = Modifier.height(12.dp))

        HrInput(
            value = uiState.confirmPassword,
            onValueChange = controller::onConfirmPasswordChanged,
            label = "Подтверждение пароля *",
            placeholder = "Повторите пароль",
            isPassword = true,
            errorText = uiState.confirmPasswordError,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HrCheckbox(
                checked = uiState.acceptedTerms,
                onCheckedChange = controller::onTermsChanged,
                label = "Согласен с ",
            )
            Text(
                text = "условиями использования",
                style = typography.bodySmall.copy(
                    color = colors.primary,
                    textDecoration = TextDecoration.Underline,
                ),
                modifier = Modifier.clickable {
                    AppLogger.debug("RegistrationScreen", "Открыты условия использования")
                    showTermsDialog = true
                },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        HrButton(
            text = "Зарегистрироваться",
            onClick = {
                scope.launch(Dispatchers.IO) {
                    controller.submit()
                }
            },
            variant = HrButtonVariant.PRIMARY,
            enabled = uiState.isSubmitEnabled,
            isLoading = uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Уже есть аккаунт? ",
                style = typography.bodySmall.copy(color = colors.secondary),
            )
            Text(
                text = "Войти",
                style = typography.bodySmall.copy(
                    color = colors.primary,
                    textDecoration = TextDecoration.Underline,
                ),
                modifier = Modifier.clickable {
                    AppLogger.info("RegistrationScreen", "Нажата ссылка «Войти»")
                    onNavigateToAuth()
                },
            )
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Условия использования", style = typography.subheader) },
            text = {
                Text(
                    text = "Используя приложение HR Connect, вы соглашаетесь на обработку персональных данных " +
                        "и соблюдение корпоративных правил конфиденциальности при работе с вакансиями и кандидатами.",
                    style = typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Закрыть", color = colors.primary)
                }
            },
        )
    }
}

/**
 * Описание назначения класса: Компонент баннера общей ошибки на экране регистрации (рефакторинг UI).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
private fun RegistrationErrorBanner(message: String) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusMd))
            .background(colors.error.copy(alpha = 0.10f))
            .padding(dimens.spaceMd),
    ) {
        Text(
            text = message,
            style = typography.bodySmall.copy(color = colors.error),
        )
    }
}
