package com.fnch.hrconnect.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.data.repository.NetLibRegistrationRepository
import com.fnch.hrconnect.domain.usecase.RegisterUseCase
import com.fnch.hrconnect.presentation.registration.RegistrationController
import com.fnch.hrconnect.presentation.registration.RegistrationScreen
import com.fnch.netlib.NetLibClientFactory
import com.fnch.netlib.core.NetworkConfig
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Корневой Composable приложения HR Connect (Спринт 3: экран регистрации).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrConnectApp() {
    HrTheme {
        val netClients = remember {
            NetLibClientFactory(NetworkConfig(baseUrl = AppConfig.BASE_API_URL))
        }
        val registrationController = remember {
            val repo = NetLibRegistrationRepository(netClients.authClient)
            RegistrationController(RegisterUseCase(repo))
        }
        var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.Registration) }

        when (currentRoute) {
            is AppRoute.Registration -> RegistrationScreen(
                controller = registrationController,
                onNavigateToAuth = { currentRoute = AppRoute.Authorization },
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Экран авторизации (Спринт 4)", style = HrTheme.typography.subheader)
                HrButton(
                    text = "Назад к регистрации",
                    onClick = { currentRoute = AppRoute.Registration },
                    variant = HrButtonVariant.SECONDARY,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}
