package com.fnch.hrconnect.presentation.vacancies

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.model.UserRole
import com.fnch.hrconnect.domain.model.Vacancy
import com.fnch.hrconnect.domain.model.VacancyColumnConfig
import com.fnch.hrconnect.domain.model.VacancyFilter
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.card.HrStatusBadge
import com.fnch.uikit.components.checkbox.HrCheckbox
import com.fnch.uikit.components.feedback.HrSnackbar
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.components.pagination.HrPagination
import com.fnch.uikit.components.select.HrSelect
import com.fnch.uikit.components.select.HrSelectOption
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Экран «Вакансии. Главная» (Спринт 5) с поиском, фильтрами, настройкой таблицы и пагинацией.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun VacanciesMainScreen(
    controller: VacanciesController,
    currentUser: UserProfile,
    onCreateVacancyClick: () -> Unit,
    onVacancyClick: (Vacancy) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val uiState = controller.listState
    val scope = rememberCoroutineScope()

    var showColumnsDialog by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (uiState.items.isEmpty() && !uiState.isLoading) {
            scope.launch(Dispatchers.IO) { controller.loadInitial() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.darkerWhite)
            .padding(horizontal = dimens.spaceLg, vertical = dimens.spaceMd),
    ) {
        if (!uiState.snackbarMessage.isNullOrBlank()) {
            HrSnackbar(
                message = uiState.snackbarMessage,
                actionLabel = "OK",
                onActionClick = controller::clearSnackbar,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Верхняя панель действий: Настроить таблицы + Создать вакансию (только для Рекрутера).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HrButton(
                text = "Настроить таблицы",
                onClick = { showColumnsDialog = true },
                variant = HrButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f),
            )
            if (currentUser.role == UserRole.RECRUITER) {
                HrButton(
                    text = "Создать вакансию",
                    onClick = onCreateVacancyClick,
                    variant = HrButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Строка поиска + кнопка «Найти» (регистронезависимый поиск по названию).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HrInput(
                value = uiState.searchInput,
                onValueChange = controller::onSearchInputChanged,
                placeholder = "Поиск по названию вакансии",
                isSearch = true,
                modifier = Modifier.weight(1f),
            )
            HrButton(
                text = "Найти",
                onClick = { scope.launch(Dispatchers.IO) { controller.applySearch() } },
                variant = HrButtonVariant.PRIMARY,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${uiState.totalCount} вакансий найдено",
                style = typography.bodySmall.copy(color = colors.secondary),
            )
            HrButton(
                text = if (uiState.filter.isActive) "Фильтры (активны)" else "Применить фильтры",
                onClick = { showFilterDialog = true },
                variant = HrButtonVariant.SECONDARY,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else if (uiState.items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Вакансии не найдены", style = typography.subheader)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Попробуйте изменить поисковый запрос или сбросить фильтры",
                    style = typography.bodySmall.copy(color = colors.secondary),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.items, key = { it.id }) { vacancy ->
                    VacancyListCard(
                        vacancy = vacancy,
                        columns = uiState.columns,
                        onClick = { onVacancyClick(vacancy) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        HrPagination(
            currentPage = uiState.currentPage,
            totalPages = uiState.totalPages,
            isLoading = uiState.isLoading,
            onPageSelected = { page -> scope.launch(Dispatchers.IO) { controller.loadVacancies(page) } },
        )
    }

    if (showColumnsDialog) {
        ColumnsSettingsDialog(
            current = uiState.columns,
            onDismiss = { showColumnsDialog = false },
            onSave = {
                controller.updateColumns(it)
                showColumnsDialog = false
            },
        )
    }

    if (showFilterDialog) {
        VacancyFilterDialog(
            initial = uiState.filter,
            departments = uiState.departments.map { HrSelectOption(it.id, it.name) },
            cities = uiState.cities.map { HrSelectOption(it.id, it.name) },
            statuses = uiState.statuses.map { HrSelectOption(it.id, it.name) },
            onDismiss = { showFilterDialog = false },
            onApply = { filter ->
                showFilterDialog = false
                scope.launch(Dispatchers.IO) { controller.applyFilter(filter) }
            },
        )
    }
}

@Composable
private fun VacancyListCard(
    vacancy: Vacancy,
    columns: VacancyColumnConfig,
    onClick: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = colors.pureWhite),
        border = BorderStroke(1.dp, colors.borderDefault),
    ) {
        Column(modifier = Modifier.padding(dimens.spaceLg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = vacancy.title,
                    style = typography.subheader.copy(color = colors.black),
                    modifier = Modifier.weight(1f),
                )
                if (columns.showStatus) {
                    Spacer(modifier = Modifier.width(8.dp))
                    HrStatusBadge(text = vacancy.status)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (columns.showDepartment && vacancy.department.isNotBlank()) {
                Text("Подразделение: ${vacancy.department}", style = typography.bodySmall.copy(color = colors.secondary))
            }
            if (columns.showCity && vacancy.city.isNotBlank()) {
                Text("Город: ${vacancy.city}", style = typography.bodySmall.copy(color = colors.secondary))
            }
            if (columns.showSalary && vacancy.salary.isNotBlank()) {
                Text("Зарплата: ${vacancy.salary}", style = typography.fieldLabel.copy(color = colors.primary))
            }
            if (columns.showApplicantsCount) {
                Text("Откликов: ${vacancy.applicantsCount}", style = typography.caption.copy(color = colors.textMuted))
            }
            if (columns.showOpenDate && vacancy.openDate.isNotBlank()) {
                Text("Открыта: ${vacancy.openDate}", style = typography.caption.copy(color = colors.textMuted))
            }
        }
    }
}

@Composable
private fun ColumnsSettingsDialog(
    current: VacancyColumnConfig,
    onDismiss: () -> Unit,
    onSave: (VacancyColumnConfig) -> Unit,
) {
    var draft by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Настроить таблицы", style = HrTheme.typography.subheader) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HrCheckbox(draft.showDepartment, { draft = draft.copy(showDepartment = it) }, label = "Подразделение")
                HrCheckbox(draft.showCity, { draft = draft.copy(showCity = it) }, label = "Город")
                HrCheckbox(draft.showSalary, { draft = draft.copy(showSalary = it) }, label = "Зарплата")
                HrCheckbox(draft.showStatus, { draft = draft.copy(showStatus = it) }, label = "Статус")
                HrCheckbox(draft.showApplicantsCount, { draft = draft.copy(showApplicantsCount = it) }, label = "Количество откликов")
                HrCheckbox(draft.showOpenDate, { draft = draft.copy(showOpenDate = it) }, label = "Дата открытия")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
        confirmButton = {
            TextButton(onClick = { onSave(draft) }) {
                Text("Сохранить", color = HrTheme.colors.primary)
            }
        },
    )
}

@Composable
private fun VacancyFilterDialog(
    initial: VacancyFilter,
    departments: List<HrSelectOption>,
    cities: List<HrSelectOption>,
    statuses: List<HrSelectOption>,
    onDismiss: () -> Unit,
    onApply: (VacancyFilter) -> Unit,
) {
    var department by remember { mutableStateOf(initial.department) }
    var city by remember { mutableStateOf(initial.city) }
    var status by remember { mutableStateOf(initial.status) }
    var onlyPublic by remember { mutableStateOf(initial.onlyPublic) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Фильтры вакансий", style = HrTheme.typography.subheader) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HrSelect(
                    options = departments,
                    selectedOption = departments.find { it.title == department },
                    onOptionSelected = { department = it.title },
                    label = "Подразделение",
                    placeholder = "Все подразделения",
                )
                HrSelect(
                    options = cities,
                    selectedOption = cities.find { it.title == city },
                    onOptionSelected = { city = it.title },
                    label = "Город",
                    placeholder = "Все города",
                )
                HrSelect(
                    options = statuses,
                    selectedOption = statuses.find { it.title == status },
                    onOptionSelected = { status = it.title },
                    label = "Статус",
                    placeholder = "Любой статус",
                )
                HrCheckbox(
                    checked = onlyPublic,
                    onCheckedChange = { onlyPublic = it },
                    label = "Только публичные вакансии",
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { onApply(VacancyFilter()) }) {
                Text("Сбросить")
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(
                        VacancyFilter(
                            department = department,
                            city = city,
                            status = status,
                            onlyPublic = onlyPublic,
                        ),
                    )
                },
            ) {
                Text("Применить", color = HrTheme.colors.primary)
            }
        },
    )
}
