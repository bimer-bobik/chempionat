package com.fnch.hrconnect.presentation.hrboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.domain.model.BoardCandidateCard
import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.HrBoardFilter
import com.fnch.uikit.components.avatar.HrAvatar
import com.fnch.uikit.components.avatar.HrAvatarSize
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.card.HrStatusBadge
import com.fnch.uikit.components.checkbox.HrCheckbox
import com.fnch.uikit.components.feedback.HrSnackbar
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.components.input.HrTextArea
import com.fnch.uikit.components.navigation.HrTopAppBar
import com.fnch.uikit.components.pagination.HrPagination
import com.fnch.uikit.components.select.HrSelect
import com.fnch.uikit.components.select.HrSelectOption
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Экран «HR доска. Главная» (Спринт 7) с поиском по ФИО, фильтрами, пагинацией и удалением карточки.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrBoardMainScreen(
    controller: HrBoardController,
    onOpenFilters: () -> Unit,
    onOpenCardDetail: (BoardCandidateCard) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val uiState = controller.boardState
    val scope = rememberCoroutineScope()

    var cardToDelete by remember { mutableStateOf<BoardCandidateCard?>(null) }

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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HrInput(
                value = uiState.searchInput,
                onValueChange = { q -> scope.launch(Dispatchers.IO) { controller.onSearchChanged(q) } },
                placeholder = "Поиск по ФИО соискателя",
                isSearch = true,
                modifier = Modifier.weight(1f),
            )
            HrButton(
                text = if (uiState.filter.isActive) "Фильтры (${uiState.filter.activeChips.size})" else "Фильтры",
                onClick = onOpenFilters,
                variant = HrButtonVariant.SECONDARY,
            )
        }

        // Чипы выбранных фильтров с возможностью быстрого снятия.
        if (uiState.filter.isActive) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                uiState.filter.activeChips.forEach { (cat, value) ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(colors.primary.copy(alpha = 0.12f))
                            .clickable { scope.launch(Dispatchers.IO) { controller.removeFilterChip(cat, value) } }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("$value ✕", style = typography.caption.copy(color = colors.primary))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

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
                Text("Карточки не найдены", style = typography.subheader)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.items, key = { it.cardId }) { card ->
                    BoardCandidateCardItem(
                        card = card,
                        onClick = { onOpenCardDetail(card) },
                        onDeleteClick = { cardToDelete = card },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HrPagination(
            currentPage = uiState.currentPage,
            totalPages = uiState.totalPages,
            isLoading = uiState.isLoading,
            onPageSelected = { page -> scope.launch(Dispatchers.IO) { controller.loadBoard(page) } },
        )
    }

    cardToDelete?.let { target ->
        RemoveBoardCardDialog(
            card = target,
            statuses = uiState.removeStatuses,
            onDismiss = { cardToDelete = null },
            onConfirmDelete = { statusId ->
                cardToDelete = null
                scope.launch(Dispatchers.IO) {
                    controller.removeCard(target.cardId, statusId) {}
                }
            },
        )
    }
}

@Composable
private fun BoardCandidateCardItem(
    card: BoardCandidateCard,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HrAvatar(fullName = card.fullName, size = HrAvatarSize.MEDIUM)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(card.fullName, style = typography.subheader.copy(color = colors.black))
                    Text(card.vacancyTitle, style = typography.bodySmall.copy(color = colors.primary))
                }
                HrStatusBadge(text = card.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Направление: ${card.direction}", style = typography.bodySmall.copy(color = colors.secondary))
            Text("Город: ${card.city} • Создано: ${card.createdAt}", style = typography.caption.copy(color = colors.textMuted))
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HrButton(
                    text = "Удалить карточку",
                    onClick = onDeleteClick,
                    variant = HrButtonVariant.DESTRUCTIVE,
                )
            }
        }
    }
}

@Composable
private fun RemoveBoardCardDialog(
    card: BoardCandidateCard,
    statuses: List<DictionaryItem>,
    onDismiss: () -> Unit,
    onConfirmDelete: (String) -> Unit,
) {
    var selectedStatus by remember { mutableStateOf<HrSelectOption?>(null) }
    val options = remember(statuses) { statuses.map { HrSelectOption(it.id, it.name) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить карточку с доски", style = HrTheme.typography.subheader) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Кандидат: ${card.fullName}", style = HrTheme.typography.bodySmall)
                HrSelect(
                    options = options,
                    selectedOption = selectedStatus,
                    onOptionSelected = { selectedStatus = it },
                    label = "Итоговый статус *",
                    placeholder = "Выберите статус для удаления",
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
        confirmButton = {
            HrButton(
                text = "Удалить",
                onClick = { selectedStatus?.let { onConfirmDelete(it.id) } },
                variant = HrButtonVariant.DESTRUCTIVE,
                enabled = selectedStatus != null,
            )
        },
    )
}

/**
 * Описание назначения класса: Экран «HR доска. Фильтры» (мульти-выбор с поиском, чипы, сброс с диалогом и закреплённая кнопка «Применить»).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrBoardFilterScreen(
    controller: HrBoardController,
    onBack: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val uiState = controller.boardState
    val scope = rememberCoroutineScope()

    var draft by remember { mutableStateOf(uiState.filter) }
    var searchText by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            HrTopAppBar(
                title = "HR доска — Фильтры",
                showBackButton = true,
                onNavigationClick = onBack,
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.pureWhite)
                    .padding(dimens.spaceLg),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HrButton(
                    text = "Применить",
                    onClick = {
                        scope.launch(Dispatchers.IO) { controller.applyFilter(draft) }
                        onBack()
                    },
                    variant = HrButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth(),
                )
                HrButton(
                    text = "Сбросить все фильтры",
                    onClick = { showResetDialog = true },
                    variant = HrButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.white)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimens.spaceLg),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HrInput(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = "Поиск внутри списков фильтров",
                isSearch = true,
            )

            MultiSelectFilterSection(
                title = "Вакансии",
                options = uiState.vacancies.map { it.name }.filter { it.contains(searchText, ignoreCase = true) },
                selected = draft.vacancies,
                onToggle = { item ->
                    draft = draft.copy(
                        vacancies = if (item in draft.vacancies) draft.vacancies - item else draft.vacancies + item,
                    )
                },
            )
            MultiSelectFilterSection(
                title = "Статус",
                options = uiState.candidateStatuses.map { it.name }.filter { it.contains(searchText, ignoreCase = true) },
                selected = draft.statuses,
                onToggle = { item ->
                    draft = draft.copy(
                        statuses = if (item in draft.statuses) draft.statuses - item else draft.statuses + item,
                    )
                },
            )
            MultiSelectFilterSection(
                title = "Подразделение",
                options = uiState.departments.map { it.name }.filter { it.contains(searchText, ignoreCase = true) },
                selected = draft.departments,
                onToggle = { item ->
                    draft = draft.copy(
                        departments = if (item in draft.departments) draft.departments - item else draft.departments + item,
                    )
                },
            )
            MultiSelectFilterSection(
                title = "Город",
                options = uiState.cities.map { it.name }.filter { it.contains(searchText, ignoreCase = true) },
                selected = draft.cities,
                onToggle = { item ->
                    draft = draft.copy(
                        cities = if (item in draft.cities) draft.cities - item else draft.cities + item,
                    )
                },
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сбросить фильтры?", style = typography.subheader) },
            text = { Text("Все выбранные параметры фильтрации будут очищены.", style = typography.bodySmall) },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Отмена") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        draft = HrBoardFilter()
                        scope.launch(Dispatchers.IO) { controller.applyFilter(HrBoardFilter()) }
                    },
                ) {
                    Text("Сбросить", color = colors.error)
                }
            },
        )
    }
}

@Composable
private fun MultiSelectFilterSection(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = HrTheme.typography.fieldLabel)
        options.forEach { option ->
            HrCheckbox(
                checked = option in selected,
                onCheckedChange = { onToggle(option) },
                label = option,
            )
        }
    }
}

/**
 * Описание назначения класса: Экран «HR доска. Карточка соискателя» (дозапрос комментария, смена статуса, выбор/удаление HR, счётчик символов).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrBoardCardDetailScreen(
    controller: HrBoardController,
    onClose: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val detail = controller.cardDetailState
    val board = controller.boardState
    val scope = rememberCoroutineScope()

    val statusOptions = remember(board.candidateStatuses) {
        listOf(HrSelectOption("__none__", "Не выбрано")) +
            board.candidateStatuses.map { HrSelectOption(it.id, it.name) }
    }
    val hrOptions = remember(board.hrStaff) {
        board.hrStaff.map { HrSelectOption(it.id, it.fullName) }
    }

    Scaffold(
        topBar = {
            HrTopAppBar(
                title = "Карточка соискателя",
                showBackButton = true,
                onNavigationClick = onClose,
            )
        },
    ) { padding ->
        val card = detail.card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.white)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimens.spaceLg),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (card == null) {
                Text("Карточка не выбрана", style = typography.bodyMedium)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HrAvatar(fullName = card.fullName, size = HrAvatarSize.LARGE)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(card.fullName, style = typography.screenHeader)
                        Text(card.vacancyTitle, style = typography.bodySmall.copy(color = colors.primary))
                        Text("${card.city} • ${card.direction}", style = typography.caption.copy(color = colors.secondary))
                    }
                }

                HrSelect(
                    options = statusOptions,
                    selectedOption = statusOptions.find { it.title == detail.currentStatus },
                    onOptionSelected = { opt ->
                        if (opt.id == "__none__") {
                            controller.onStatusSelected(null)
                        } else {
                            board.candidateStatuses.find { it.id == opt.id }?.let(controller::onStatusSelected)
                        }
                    },
                    label = "Статус соискателя",
                    placeholder = "Выберите статус",
                )

                HrSelect(
                    options = hrOptions,
                    selectedOption = hrOptions.find { it.id == detail.currentHrId },
                    onOptionSelected = { opt ->
                        board.hrStaff.find { it.id == opt.id }?.let(controller::onHrSelected)
                    },
                    label = "HR-специалист",
                    placeholder = "Не назначен",
                )

                if (detail.currentHrId != null) {
                    HrButton(
                        text = "Удалить HR",
                        onClick = controller::clearHr,
                        variant = HrButtonVariant.SECONDARY,
                    )
                }

                HrTextArea(
                    value = detail.currentComment,
                    onValueChange = controller::onCommentChanged,
                    label = "Комментарий",
                    placeholder = "Введите комментарий по кандидату",
                )
                Text(
                    text = "Символов: ${detail.currentComment.length}",
                    style = typography.caption.copy(color = colors.textMuted),
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HrButton(
                        text = "Закрыть",
                        onClick = onClose,
                        variant = HrButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f),
                    )
                    HrButton(
                        text = "Сохранить",
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                controller.saveCardChanges(onSaved = onClose)
                            }
                        },
                        variant = HrButtonVariant.PRIMARY,
                        enabled = detail.hasChanges,
                        isLoading = detail.isSaving,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
