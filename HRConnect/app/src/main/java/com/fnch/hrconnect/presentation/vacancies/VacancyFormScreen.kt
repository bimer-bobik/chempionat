package com.fnch.hrconnect.presentation.vacancies

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppLogger
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.checkbox.HrCheckbox
import com.fnch.uikit.components.feedback.HrStepProgressBar
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.components.input.HrTextArea
import com.fnch.uikit.components.navigation.HrTopAppBar
import com.fnch.uikit.components.select.HrSelect
import com.fnch.uikit.components.select.HrSelectOption
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: 3-шаговая форма «Вакансии. Создание / Редактирование» (Спринт 5).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun VacancyFormScreen(
    controller: VacanciesController,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val form = controller.formState
    val dicts = controller.listState
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showUnsavedDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                var fileName = "attachment.pdf"
                var fileSize = 0L
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) fileName = cursor.getString(nameIdx)
                        if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                    }
                }
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                controller.attachFile(fileName, if (fileSize > 0) fileSize else bytes.size.toLong(), mime, bytes)
            } catch (ex: Exception) {
                AppLogger.error("VacancyFormScreen", "Ошибка чтения выбранного файла", ex.message.orEmpty(), ex)
            }
        }
    }

    val handleCloseAttempt = {
        if (form.hasUnsavedChanges) {
            showUnsavedDialog = true
        } else {
            onClose()
        }
    }

    Scaffold(
        topBar = {
            HrTopAppBar(
                title = if (form.isEditMode) "Редактирование вакансии" else "Создание вакансии",
                showBackButton = true,
                onNavigationClick = handleCloseAttempt,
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
            HrStepProgressBar(
                currentStep = form.currentStep,
                totalSteps = 3,
                title = "Шаг заполнения вакансии",
            )

            if (!form.submitError.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(dimens.radiusMd))
                        .background(colors.error.copy(alpha = 0.10f))
                        .padding(dimens.spaceMd),
                ) {
                    Text(form.submitError, style = typography.bodySmall.copy(color = colors.error))
                }
            }

            when (form.currentStep) {
                1 -> StepOneFields(
                    form = form,
                    departments = dicts.departments.map { HrSelectOption(it.id, it.name) },
                    positions = dicts.positions.map { HrSelectOption(it.id, it.name) },
                    cities = dicts.cities.map { HrSelectOption(it.id, it.name) },
                    onUpdate = controller::updateForm,
                )
                2 -> StepTwoFields(
                    form = form,
                    onUpdate = controller::updateForm,
                    onPickFile = { filePicker.launch(arrayOf("*/*")) },
                    onRemoveFile = controller::removeFile,
                )
                else -> StepThreeFields(
                    form = form,
                    hrOptions = dicts.hrManagers.map { HrSelectOption(it.id, it.fullName) },
                    onSelectHr = { opt ->
                        dicts.hrManagers.find { it.id == opt.id }?.let { staff ->
                            scope.launch(Dispatchers.IO) { controller.selectHrManager(staff) }
                        }
                    },
                    onUpdate = controller::updateForm,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (form.currentStep == 1) {
                    HrButton(
                        text = "Закрыть",
                        onClick = handleCloseAttempt,
                        variant = HrButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    HrButton(
                        text = "Назад",
                        onClick = controller::prevStep,
                        variant = HrButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (form.currentStep < 3) {
                    HrButton(
                        text = "Продолжить",
                        onClick = controller::nextStep,
                        variant = HrButtonVariant.PRIMARY,
                        enabled = controller.isCurrentStepValid(),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    HrButton(
                        text = if (form.isEditMode) "Сохранить" else "Создать вакансию",
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                controller.submitForm(onSuccess = onSaved)
                            }
                        },
                        variant = HrButtonVariant.PRIMARY,
                        enabled = controller.isCurrentStepValid(),
                        isLoading = form.isSaving,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text("Несохранённые изменения", style = typography.subheader) },
            text = {
                Text(
                    "Вы внесли изменения в форму вакансии. Выйти без сохранения?",
                    style = typography.bodySmall,
                )
            },
            dismissButton = {
                TextButton(onClick = { showUnsavedDialog = false }) { Text("Остаться") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnsavedDialog = false
                        onClose()
                    },
                ) {
                    Text("Выйти", color = colors.error)
                }
            },
        )
    }
}

@Composable
private fun StepOneFields(
    form: VacancyFormUiState,
    departments: List<HrSelectOption>,
    positions: List<HrSelectOption>,
    cities: List<HrSelectOption>,
    onUpdate: ((VacancyFormUiState) -> VacancyFormUiState) -> Unit,
) {
    HrInput(
        value = form.title,
        onValueChange = { v -> onUpdate { it.copy(title = v) } },
        label = "Название вакансии *",
        placeholder = "Например: Android-разработчик",
        errorText = form.titleError,
    )
    HrSelect(
        options = departments,
        selectedOption = departments.find { it.title == form.department },
        onOptionSelected = { opt -> onUpdate { it.copy(department = opt.title) } },
        label = "Подразделение",
        placeholder = "Выберите подразделение",
    )
    HrInput(
        value = form.openDate,
        onValueChange = { v -> onUpdate { it.copy(openDate = v) } },
        label = "Дата открытия *",
        placeholder = "ДД.ММ.ГГГГ",
        errorText = form.openDateError,
    )
    HrSelect(
        options = positions,
        selectedOption = positions.find { it.title == form.position },
        onOptionSelected = { opt -> onUpdate { it.copy(position = opt.title) } },
        label = "Должность *",
        placeholder = "Выберите должность",
        errorText = form.positionError,
    )
    HrInput(
        value = form.salary,
        onValueChange = { v -> onUpdate { it.copy(salary = v) } },
        label = "Зарплата *",
        placeholder = "Например: 200 000 - 250 000 ₽",
        errorText = form.salaryError,
    )
    HrCheckbox(
        checked = form.isPublic,
        onCheckedChange = { checked -> onUpdate { it.copy(isPublic = checked) } },
        label = "Публичная вакансия",
    )
    HrInput(
        value = form.requiredCount,
        onValueChange = { v -> onUpdate { it.copy(requiredCount = v) } },
        label = "Требуемое количество *",
        placeholder = "1",
        errorText = form.requiredCountError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    HrInput(
        value = form.experience,
        onValueChange = { v -> onUpdate { it.copy(experience = v) } },
        label = "Опыт работы",
        placeholder = "Например: От 2 лет",
    )
    HrSelect(
        options = cities,
        selectedOption = cities.find { it.title == form.city },
        onOptionSelected = { opt -> onUpdate { it.copy(city = opt.title) } },
        label = "Город",
        placeholder = "Выберите город",
    )
}

@Composable
private fun StepTwoFields(
    form: VacancyFormUiState,
    onUpdate: ((VacancyFormUiState) -> VacancyFormUiState) -> Unit,
    onPickFile: () -> Unit,
    onRemoveFile: (String) -> Unit,
) {
    HrTextArea(
        value = form.description,
        onValueChange = { v -> onUpdate { it.copy(description = v) } },
        label = "Описание и обязанности *",
        placeholder = "Опишите ключевые задачи позиции",
        errorText = form.descriptionError,
    )
    HrTextArea(
        value = form.conditions,
        onValueChange = { v -> onUpdate { it.copy(conditions = v) } },
        label = "Условия",
        placeholder = "График, бонусы, формат работы",
    )
    HrTextArea(
        value = form.requirements,
        onValueChange = { v -> onUpdate { it.copy(requirements = v) } },
        label = "Требования",
        placeholder = "Стек технологий и навыки",
    )
    HrTextArea(
        value = form.techQuestions,
        onValueChange = { v -> onUpdate { it.copy(techQuestions = v) } },
        label = "Технические вопросы",
        placeholder = "Вопросы для технического интервью",
    )
    HrTextArea(
        value = form.testTask,
        onValueChange = { v -> onUpdate { it.copy(testTask = v) } },
        label = "Тестовое задание",
        placeholder = "Описание тестового задания",
    )
    if (!form.longTextError.isNullOrBlank()) {
        Text(form.longTextError, style = HrTheme.typography.caption.copy(color = HrTheme.colors.error))
    }

    HrButton(
        text = "Прикрепить файл (PDF, DOC, PNG, до 10 МБ)",
        onClick = onPickFile,
        variant = HrButtonVariant.SECONDARY,
        modifier = Modifier.fillMaxWidth(),
    )
    if (!form.fileError.isNullOrBlank()) {
        Text(form.fileError, style = HrTheme.typography.caption.copy(color = HrTheme.colors.error))
    }

    form.files.forEach { file ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${file.fileName} (${(file.sizeBytes / 1024).coerceAtLeast(1)} КБ)",
                style = HrTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { onRemoveFile(file.id) }) {
                Text("Удалить", color = HrTheme.colors.error)
            }
        }
    }
}

@Composable
private fun StepThreeFields(
    form: VacancyFormUiState,
    hrOptions: List<HrSelectOption>,
    onSelectHr: (HrSelectOption) -> Unit,
    onUpdate: ((VacancyFormUiState) -> VacancyFormUiState) -> Unit,
) {
    HrSelect(
        options = hrOptions,
        selectedOption = hrOptions.find { it.id == form.hrManagerId || it.title == form.hrManagerName },
        onOptionSelected = onSelectHr,
        label = "HR-менеджер",
        placeholder = "Выберите HR-менеджера",
    )
    HrInput(
        value = form.phone,
        onValueChange = { v -> onUpdate { it.copy(phone = v) } },
        label = "Телефон",
        placeholder = "+7 (999) 000-00-00",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    )
    HrInput(
        value = form.email,
        onValueChange = { v -> onUpdate { it.copy(email = v) } },
        label = "Email (подгружается автоматически, редактируемый)",
        placeholder = "hr@company.ru",
        errorText = form.emailError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
    )
    HrInput(
        value = form.responsible,
        onValueChange = { v -> onUpdate { it.copy(responsible = v) } },
        label = "Ответственный",
        placeholder = "ФИО ответственного",
    )
}
