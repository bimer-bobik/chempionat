package com.fnch.hrconnect.presentation.navigation

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.data.repository.NetLibAuthRepository
import com.fnch.hrconnect.data.repository.NetLibRegistrationRepository
import com.fnch.hrconnect.data.storage.SharedPrefsSessionStorage
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.model.UserRole
import com.fnch.hrconnect.domain.usecase.LoginUseCase
import com.fnch.hrconnect.domain.usecase.RegisterUseCase
import com.fnch.hrconnect.presentation.auth.AuthController
import com.fnch.hrconnect.presentation.auth.AuthScreen
import com.fnch.hrconnect.presentation.auth.PostLoginLoadingScreen
import com.fnch.hrconnect.presentation.registration.RegistrationController
import com.fnch.hrconnect.presentation.registration.RegistrationScreen
import com.fnch.netlib.NetLibClientFactory
import com.fnch.netlib.core.NetworkConfig
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.navigation.HrBottomBar
import com.fnch.uikit.components.navigation.HrBottomTab
import com.fnch.uikit.components.navigation.HrTopAppBar
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Корневой Composable приложения HR Connect (Спринты 3–4: Регистрация, Авторизация, Post-Login Loading и сохранение сессии).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrConnectApp(appContext: Context) {
    HrTheme {
        val sessionStorage = remember { SharedPrefsSessionStorage(appContext) }
        val netClients = remember {
            NetLibClientFactory(NetworkConfig(baseUrl = AppConfig.BASE_API_URL))
        }
        val authRepository = remember { NetLibAuthRepository(netClients.authClient) }
        val registrationController = remember {
            RegistrationController(RegisterUseCase(NetLibRegistrationRepository(netClients.authClient)))
        }
        val authController = remember {
            AuthController(LoginUseCase(authRepository, sessionStorage))
        }

        val restoredSession = remember { sessionStorage.loadSession() }
        var currentUser by remember {
            mutableStateOf(
                restoredSession?.profile ?: UserProfile(
                    id = "hr-1",
                    email = "recruiter@hrconnect.ru",
                    firstName = "Анна",
                    lastName = "Смирнова",
                    role = UserRole.RECRUITER,
                ),
            )
        }
        var currentRoute by remember {
            mutableStateOf<AppRoute>(
                if (restoredSession != null) AppRoute.PostLoginLoading else AppRoute.Authorization,
            )
        }

        LaunchedEffect(restoredSession) {
            if (restoredSession != null) {
                netClients.tokenProvider.setToken(restoredSession.token)
            }
        }

        when (currentRoute) {
            is AppRoute.Registration -> RegistrationScreen(
                controller = registrationController,
                onNavigateToAuth = { currentRoute = AppRoute.Authorization },
            )
            is AppRoute.Authorization -> AuthScreen(
                controller = authController,
                onAuthSuccess = { profile ->
                    currentUser = profile
                    currentRoute = AppRoute.PostLoginLoading
                },
                onNavigateToRegistration = { currentRoute = AppRoute.Registration },
            )
            is AppRoute.PostLoginLoading -> PostLoginLoadingScreen(
                onFinished = {
                    val savedKey = sessionStorage.getLastRoute()
                    currentRoute = routeFromKey(savedKey)
                },
            )
            else -> WorkspaceShellPlaceholder(
                currentRoute = currentRoute,
                currentUser = currentUser,
                onTabSelected = { tab ->
                    val nextRoute = when (tab) {
                        HrBottomTab.HR_BOARD -> AppRoute.HrBoard
                        HrBottomTab.APPLICANTS -> AppRoute.Applicants
                        HrBottomTab.VACANCIES -> AppRoute.Vacancies
                    }
                    sessionStorage.saveLastRoute(nextRoute.routeKey)
                    currentRoute = nextRoute
                },
                onLogout = {
                    AppLogger.info("HrConnectApp", "Пользователь вышел из системы", currentUser.email)
                    authRepository.logout()
                    sessionStorage.clearSession()
                    currentRoute = AppRoute.Authorization
                },
            )
        }
    }
}

private fun routeFromKey(key: String?): AppRoute = when (key) {
    AppRoute.Applicants.routeKey -> AppRoute.Applicants
    AppRoute.Vacancies.routeKey -> AppRoute.Vacancies
    else -> AppRoute.HrBoard
}

@Composable
private fun WorkspaceShellPlaceholder(
    currentRoute: AppRoute,
    currentUser: UserProfile,
    onTabSelected: (HrBottomTab) -> Unit,
    onLogout: () -> Unit,
) {
    val selectedTab = when (currentRoute) {
        is AppRoute.Applicants -> HrBottomTab.APPLICANTS
        is AppRoute.Vacancies -> HrBottomTab.VACANCIES
        else -> HrBottomTab.HR_BOARD
    }
    Scaffold(
        topBar = {
            HrTopAppBar(
                title = selectedTab.title,
                avatarName = currentUser.fullName,
            )
        },
        bottomBar = {
            HrBottomBar(
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HrTheme.colors.white)
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Добро пожаловать, ${currentUser.fullName}",
                style = HrTheme.typography.subheader,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Роль: ${currentUser.role.displayName}",
                style = HrTheme.typography.bodySmall.copy(color = HrTheme.colors.secondary),
            )
            Spacer(modifier = Modifier.height(24.dp))
            HrButton(
                text = "Выйти из аккаунта",
                onClick = onLogout,
                variant = HrButtonVariant.SECONDARY,
            )
        }
    }
}
