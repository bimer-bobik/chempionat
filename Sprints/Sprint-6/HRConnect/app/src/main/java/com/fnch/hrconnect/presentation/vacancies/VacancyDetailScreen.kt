package com.fnch.hrconnect.presentation.vacancies

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.model.UserRole
import com.fnch.hrconnect.domain.model.Vacancy
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.card.HrStatusBadge
import com.fnch.uikit.components.navigation.HrTopAppBar
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Экран «Вакансии. ID» (Спринт 5) с ролевым разграничением Рекрутер / Сорсер.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun VacancyDetailScreen(
    vacancyId: String,
    controller: VacanciesController,
    currentUser: UserProfile,
    onBack: () -> Unit,
    onEditClick: (Vacancy) -> Unit,
    onDeleted: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val scope = rememberCoroutineScope()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(vacancyId) {
        scope.launch(Dispatchers.IO) { controller.loadVacancyDetail(vacancyId) }
    }

    val vacancy = controller.selectedVacancy
    val error = controller.detailError

    Scaffold(
        topBar = {
            HrTopAppBar(
                title = "Вакансия",
                showBackButton = true,
                onNavigationClick = onBack,
            )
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
            if (!error.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(dimens.radiusMd))
                        .background(colors.error.copy(alpha = 0.10f))
                        .padding(dimens.spaceMd),
                ) {
                    Text(error, style = typography.bodySmall.copy(color = colors.error))
                }
            }

            if (vacancy == null) {
                Text("Загрузка данных вакансии...", style = typography.bodyMedium)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(vacancy.title, style = typography.screenHeader, modifier = Modifier.weight(1f))
                    HrStatusBadge(text = vacancy.status)
                }

                DetailRow("Подразделение", vacancy.department)
                DetailRow("Должность", vacancy.position)
                DetailRow("Зарплата", vacancy.salary)
                DetailRow("Город", vacancy.city)
                DetailRow("Дата открытия", vacancy.openDate)
                DetailRow("Требуемое количество", vacancy.requiredCount.toString())
                DetailRow("Опыт", vacancy.experience)
                DetailRow("Публичная вакансия", if (vacancy.isPublic) "Да" else "Нет")
                DetailRow("Отклики", vacancy.applicantsCount.toString())

                DetailSection("Описание и обязанности", vacancy.description)
                DetailSection("Условия", vacancy.conditions)
                DetailSection("Требования", vacancy.requirements)
                DetailSection("Технические вопросы", vacancy.techQuestions)
                DetailSection("Тестовое задание", vacancy.testTask)

                DetailRow("HR-менеджер", vacancy.hrManagerName)
                DetailRow("Телефон", vacancy.phone)
                DetailRow("Email", vacancy.email)
                DetailRow("Ответственный", vacancy.responsible)

                if (vacancy.files.isNotEmpty()) {
                    Text("Прикреплённые файлы", style = typography.fieldLabel)
                    vacancy.files.forEach { file ->
                        Text(
                            text = "• ${file.fileName} (${file.sizeBytes / 1024} КБ)",
                            style = typography.bodySmall.copy(color = colors.primary),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Сорсер видит вакансию только для чтения; Рекрутер может редактировать и удалять.
                if (currentUser.role == UserRole.RECRUITER) {
                    HrButton(
                        text = "Редактировать вакансию",
                        onClick = { onEditClick(vacancy) },
                        variant = HrButtonVariant.PRIMARY,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HrButton(
                        text = "Удалить вакансию",
                        onClick = { showDeleteConfirm = true },
                        variant = HrButtonVariant.DESTRUCTIVE,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        text = "Режим просмотра (Сорсер): редактирование и удаление недоступны.",
                        style = typography.caption.copy(color = colors.textMuted),
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && vacancy != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Удалить вакансию?", style = typography.subheader) },
            text = {
                Text(
                    "Вы уверены, что хотите удалить вакансию «${vacancy.title}»? Действие необратимо.",
                    style = typography.bodySmall,
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Отмена") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        scope.launch(Dispatchers.IO) {
                            controller.deleteVacancy(vacancy.id, onSuccess = onDeleted)
                        }
                    },
                ) {
                    Text("Удалить", color = colors.error)
                }
            },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    if (value.isBlank()) return
    Column {
        Text(label, style = HrTheme.typography.caption.copy(color = HrTheme.colors.textMuted))
        Text(value, style = HrTheme.typography.bodyMedium.copy(color = HrTheme.colors.black))
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    if (body.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = HrTheme.typography.fieldLabel.copy(color = HrTheme.colors.black))
        Text(body, style = HrTheme.typography.bodySmall.copy(color = HrTheme.colors.secondary))
    }
}
