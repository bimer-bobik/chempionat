package com.fnch.hrconnect.presentation.navigation

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.data.ai.OnDeviceAiAssistantEngine
import com.fnch.hrconnect.data.repository.NetLibApplicantRepository
import com.fnch.hrconnect.data.repository.NetLibAuthRepository
import com.fnch.hrconnect.data.repository.NetLibHrBoardRepository
import com.fnch.hrconnect.data.repository.NetLibRegistrationRepository
import com.fnch.hrconnect.data.repository.NetLibVacancyRepository
import com.fnch.hrconnect.data.storage.SharedPrefsSessionStorage
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.model.UserRole
import com.fnch.hrconnect.domain.repository.IOnDeviceAiEngine
import com.fnch.hrconnect.domain.usecase.LoginUseCase
import com.fnch.hrconnect.domain.usecase.RegisterUseCase
import com.fnch.hrconnect.presentation.ai.AiAssistantDialog
import com.fnch.hrconnect.presentation.applicants.ApplicantsController
import com.fnch.hrconnect.presentation.applicants.ApplicantsMainScreen
import com.fnch.hrconnect.presentation.auth.AuthController
import com.fnch.hrconnect.presentation.auth.AuthScreen
import com.fnch.hrconnect.presentation.auth.PostLoginLoadingScreen
import com.fnch.hrconnect.presentation.hrboard.HrBoardCardDetailScreen
import com.fnch.hrconnect.presentation.hrboard.HrBoardController
import com.fnch.hrconnect.presentation.hrboard.HrBoardFilterScreen
import com.fnch.hrconnect.presentation.hrboard.HrBoardMainScreen
import com.fnch.hrconnect.presentation.registration.RegistrationController
import com.fnch.hrconnect.presentation.registration.RegistrationScreen
import com.fnch.hrconnect.presentation.vacancies.VacanciesController
import com.fnch.hrconnect.presentation.vacancies.VacanciesMainScreen
import com.fnch.hrconnect.presentation.vacancies.VacancyDetailScreen
import com.fnch.hrconnect.presentation.vacancies.VacancyFormScreen
import com.fnch.netlib.NetLibClientFactory
import com.fnch.netlib.core.NetworkConfig
import com.fnch.uikit.components.navigation.HrBottomBar
import com.fnch.uikit.components.navigation.HrBottomTab
import com.fnch.uikit.components.navigation.HrTopAppBar
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Корневой Composable приложения HR Connect (Спринты 1–7: полный функционал + локальный AI-помощник).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrConnectApp(appContext: Context) {
    HrTheme {
        val scope = rememberCoroutineScope()
        val sessionStorage = remember { SharedPrefsSessionStorage(appContext) }
        val netClients = remember {
            NetLibClientFactory(NetworkConfig(baseUrl = AppConfig.BASE_API_URL))
        }
        val authRepository = remember { NetLibAuthRepository(netClients.authClient) }
        val vacancyRepository = remember {
            NetLibVacancyRepository(
                vacancyClient = netClients.vacancyClient,
                applicantClient = netClients.applicantClient,
                dictionaryClient = netClients.dictionaryClient,
            )
        }
        val hrBoardRepository = remember {
            NetLibHrBoardRepository(
                cardClient = netClients.candidateCardClient,
                dictionaryClient = netClients.dictionaryClient,
                applicantClient = netClients.applicantClient,
            )
        }
        val aiEngine: IOnDeviceAiEngine = remember { OnDeviceAiAssistantEngine(appContext) }

        val registrationController = remember {
            RegistrationController(RegisterUseCase(NetLibRegistrationRepository(netClients.authClient)))
        }
        val authController = remember {
            AuthController(LoginUseCase(authRepository, sessionStorage))
        }
        val vacanciesController = remember { VacanciesController(vacancyRepository) }
        val applicantsController = remember {
            ApplicantsController(NetLibApplicantRepository(netClients.applicantClient))
        }
        val hrBoardController = remember { HrBoardController(hrBoardRepository) }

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
        var showAiAssistant by remember { mutableStateOf(false) }

        LaunchedEffect(restoredSession) {
            if (restoredSession != null) {
                netClients.tokenProvider.setToken(restoredSession.token)
            }
        }

        when (val route = currentRoute) {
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
            is AppRoute.HrBoardFilters -> HrBoardFilterScreen(
                controller = hrBoardController,
                onBack = { currentRoute = AppRoute.HrBoard },
            )
            is AppRoute.HrBoardCardDetail -> HrBoardCardDetailScreen(
                controller = hrBoardController,
                onClose = { currentRoute = AppRoute.HrBoard },
            )
            is AppRoute.VacancyDetail -> VacancyDetailScreen(
                vacancyId = route.vacancyId,
                controller = vacanciesController,
                currentUser = currentUser,
                onBack = { currentRoute = AppRoute.Vacancies },
                onEditClick = { vacancy ->
                    vacanciesController.startEditForm(vacancy)
                    currentRoute = AppRoute.VacancyEdit(vacancy.id)
                },
                onDeleted = { currentRoute = AppRoute.Vacancies },
            )
            is AppRoute.VacancyCreate, is AppRoute.VacancyEdit -> VacancyFormScreen(
                controller = vacanciesController,
                onClose = { currentRoute = AppRoute.Vacancies },
                onSaved = { currentRoute = AppRoute.Vacancies },
            )
            else -> MainTabbedWorkspace(
                currentRoute = route,
                currentUser = currentUser,
                vacanciesController = vacanciesController,
                applicantsController = applicantsController,
                hrBoardController = hrBoardController,
                onTabSelected = { tab ->
                    val nextRoute = when (tab) {
                        HrBottomTab.HR_BOARD -> AppRoute.HrBoard
                        HrBottomTab.APPLICANTS -> AppRoute.Applicants
                        HrBottomTab.VACANCIES -> AppRoute.Vacancies
                    }
                    sessionStorage.saveLastRoute(nextRoute.routeKey)
                    currentRoute = nextRoute
                },
                onOpenBoardFilters = { currentRoute = AppRoute.HrBoardFilters },
                onOpenBoardCard = { card ->
                    scope.launch(Dispatchers.IO) { hrBoardController.openCard(card) }
                    currentRoute = AppRoute.HrBoardCardDetail
                },
                onCreateVacancy = {
                    vacanciesController.startCreateForm()
                    currentRoute = AppRoute.VacancyCreate
                },
                onOpenVacancyDetail = { vacancyId ->
                    currentRoute = AppRoute.VacancyDetail(vacancyId)
                },
                onOpenAiAssistant = {
                    AppLogger.info("HrConnectApp", "Открыт локальный AI-помощник")
                    showAiAssistant = true
                },
                onLogout = {
                    AppLogger.info("HrConnectApp", "Пользователь вышел из системы", currentUser.email)
                    authRepository.logout()
                    sessionStorage.clearSession()
                    currentRoute = AppRoute.Authorization
                },
            )
        }

        if (showAiAssistant) {
            AiAssistantDialog(
                aiEngine = aiEngine,
                onDismiss = { showAiAssistant = false },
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
private fun MainTabbedWorkspace(
    currentRoute: AppRoute,
    currentUser: UserProfile,
    vacanciesController: VacanciesController,
    applicantsController: ApplicantsController,
    hrBoardController: HrBoardController,
    onTabSelected: (HrBottomTab) -> Unit,
    onOpenBoardFilters: () -> Unit,
    onOpenBoardCard: (com.fnch.hrconnect.domain.model.BoardCandidateCard) -> Unit,
    onCreateVacancy: () -> Unit,
    onOpenVacancyDetail: (String) -> Unit,
    onOpenAiAssistant: () -> Unit,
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
                onMoreClick = onLogout,
            )
        },
        bottomBar = {
            HrBottomBar(
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAiAssistant,
                containerColor = HrTheme.colors.primary,
                contentColor = HrTheme.colors.white,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "AI-помощник",
                )
            }
        },
    ) { padding ->
        when (selectedTab) {
            HrBottomTab.HR_BOARD -> HrBoardMainScreen(
                controller = hrBoardController,
                onOpenFilters = onOpenBoardFilters,
                onOpenCardDetail = onOpenBoardCard,
                modifier = Modifier.padding(padding),
            )
            HrBottomTab.APPLICANTS -> ApplicantsMainScreen(
                controller = applicantsController,
                modifier = Modifier.padding(padding),
            )
            HrBottomTab.VACANCIES -> VacanciesMainScreen(
                controller = vacanciesController,
                currentUser = currentUser,
                onCreateVacancyClick = onCreateVacancy,
                onVacancyClick = { vacancy -> onOpenVacancyDetail(vacancy.id) },
                modifier = Modifier.padding(padding),
            )
        }
    }
}
