package com.fnch.hrconnect.presentation.vacancies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.StaffOption
import com.fnch.hrconnect.domain.model.Vacancy
import com.fnch.hrconnect.domain.model.VacancyAttachment
import com.fnch.hrconnect.domain.model.VacancyColumnConfig
import com.fnch.hrconnect.domain.model.VacancyFilter
import com.fnch.hrconnect.domain.model.VacancyOperationResult
import com.fnch.hrconnect.domain.repository.VacancyRepository
import com.fnch.hrconnect.domain.validation.VacancyFormValidator
import java.util.UUID

/**
 * Описание назначения класса: Состояние главного экрана списка вакансий.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class VacanciesListUiState(
    val items: List<Vacancy> = emptyList(),
    val totalCount: Int = 0,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val searchInput: String = "",
    val appliedSearch: String = "",
    val filter: VacancyFilter = VacancyFilter(),
    val columns: VacancyColumnConfig = VacancyColumnConfig(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val departments: List<DictionaryItem> = emptyList(),
    val positions: List<DictionaryItem> = emptyList(),
    val cities: List<DictionaryItem> = emptyList(),
    val statuses: List<DictionaryItem> = emptyList(),
    val hrManagers: List<StaffOption> = emptyList(),
)

/**
 * Описание назначения класса: Состояние 3-шаговой формы создания/редактирования вакансии.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class VacancyFormUiState(
    val editingVacancyId: String? = null,
    val currentStep: Int = 1,
    val title: String = "",
    val department: String = "",
    val openDate: String = "08.12.2026",
    val position: String = "",
    val salary: String = "",
    val isPublic: Boolean = true,
    val requiredCount: String = "1",
    val experience: String = "",
    val city: String = "",
    val description: String = "",
    val conditions: String = "",
    val requirements: String = "",
    val techQuestions: String = "",
    val testTask: String = "",
    val files: List<VacancyAttachment> = emptyList(),
    val hrManagerId: String = "",
    val hrManagerName: String = "",
    val phone: String = "",
    val email: String = "",
    val responsible: String = "",
    val titleError: String? = null,
    val openDateError: String? = null,
    val positionError: String? = null,
    val salaryError: String? = null,
    val requiredCountError: String? = null,
    val descriptionError: String? = null,
    val longTextError: String? = null,
    val fileError: String? = null,
    val emailError: String? = null,
    val submitError: String? = null,
    val isSaving: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
) {
    val isEditMode: Boolean get() = !editingVacancyId.isNullOrBlank()
}

/**
 * Описание назначения класса: Контроллер раздела «Вакансии» (список, карточка, создание и редактирование).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class VacanciesController(
    private val repository: VacancyRepository,
    private val validator: VacancyFormValidator = VacancyFormValidator(),
) {

    var listState: VacanciesListUiState by mutableStateOf(VacanciesListUiState())
        private set

    var selectedVacancy: Vacancy? by mutableStateOf(null)
        private set

    var detailError: String? by mutableStateOf(null)
        private set

    var formState: VacancyFormUiState by mutableStateOf(VacancyFormUiState())
        private set

    /**
     * Загружает справочники и первую страницу списка вакансий.
     */
    fun loadInitial() {
        listState = listState.copy(
            departments = repository.getDepartments(),
            positions = repository.getPositions(),
            cities = repository.getCities(),
            statuses = repository.getStatuses(),
            hrManagers = repository.getHrManagers(),
        )
        loadVacancies(page = 1)
    }

    /**
     * Загружает страницу вакансий с текущими фильтрами и поисковым запросом.
     */
    fun loadVacancies(page: Int = listState.currentPage) {
        listState = listState.copy(isLoading = true, errorMessage = null)
        when (
            val result = repository.getVacancies(
                page = page,
                pageSize = AppConfig.DEFAULT_PAGE_SIZE,
                searchQuery = listState.appliedSearch,
                filter = listState.filter,
            )
        ) {
            is VacancyOperationResult.Success -> {
                val paged = result.data
                listState = listState.copy(
                    items = paged.items,
                    totalCount = paged.totalCount,
                    currentPage = paged.currentPage,
                    totalPages = paged.totalPages,
                    isLoading = false,
                )
            }
            is VacancyOperationResult.Error -> {
                listState = listState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun onSearchInputChanged(value: String) {
        listState = listState.copy(searchInput = value)
    }

    /**
     * Запускает регистронезависимый поиск по нажатию на кнопку поиска.
     */
    fun applySearch() {
        AppLogger.info("VacanciesScreen", "Запуск поиска вакансий", listState.searchInput)
        listState = listState.copy(appliedSearch = listState.searchInput)
        loadVacancies(page = 1)
    }

    fun applyFilter(filter: VacancyFilter) {
        AppLogger.info("VacanciesScreen", "Применение фильтров вакансий", filter.toString())
        listState = listState.copy(filter = filter)
        loadVacancies(page = 1)
    }

    fun updateColumns(config: VacancyColumnConfig) {
        AppLogger.debug("VacanciesScreen", "Обновление видимых столбцов", config.toString())
        listState = listState.copy(columns = config)
    }

    fun clearSnackbar() {
        listState = listState.copy(snackbarMessage = null)
    }

    /**
     * Загружает детальную карточку вакансии по ID.
     */
    fun loadVacancyDetail(id: String) {
        detailError = null
        when (val result = repository.getVacancyById(id)) {
            is VacancyOperationResult.Success -> selectedVacancy = result.data
            is VacancyOperationResult.Error -> detailError = result.message
        }
    }

    /**
     * Удаляет вакансию с проверкой бизнес-ограничений (соискатели/события).
     */
    fun deleteVacancy(id: String, onSuccess: () -> Unit) {
        detailError = null
        when (val result = repository.deleteVacancy(id)) {
            is VacancyOperationResult.Success -> {
                selectedVacancy = null
                listState = listState.copy(snackbarMessage = "Вакансия успешно удалена")
                loadVacancies(page = 1)
                onSuccess()
            }
            is VacancyOperationResult.Error -> {
                detailError = result.message
            }
        }
    }

    /**
     * Подготавливает чистую форму для создания новой вакансии.
     */
    fun startCreateForm() {
        if (listState.departments.isEmpty()) loadInitial()
        formState = VacancyFormUiState()
    }

    /**
     * Заполняет форму существующей вакансией для режима редактирования.
     */
    fun startEditForm(vacancy: Vacancy) {
        if (listState.departments.isEmpty()) loadInitial()
        formState = VacancyFormUiState(
            editingVacancyId = vacancy.id,
            currentStep = 1,
            title = vacancy.title,
            department = vacancy.department,
            openDate = vacancy.openDate,
            position = vacancy.position,
            salary = vacancy.salary,
            isPublic = vacancy.isPublic,
            requiredCount = vacancy.requiredCount.toString(),
            experience = vacancy.experience,
            city = vacancy.city,
            description = vacancy.description,
            conditions = vacancy.conditions,
            requirements = vacancy.requirements,
            techQuestions = vacancy.techQuestions,
            testTask = vacancy.testTask,
            files = vacancy.files,
            hrManagerId = vacancy.hrManagerId,
            hrManagerName = vacancy.hrManagerName,
            phone = vacancy.phone,
            email = vacancy.email,
            responsible = vacancy.responsible,
            hasUnsavedChanges = false,
        )
    }

    fun updateForm(transform: (VacancyFormUiState) -> VacancyFormUiState) {
        val next = transform(formState).copy(hasUnsavedChanges = true, submitError = null)
        formState = revalidate(next)
    }

    /**
     * Выбирает HR-менеджера и автоматически подгружает его email через GET /employee/{id}.
     */
    fun selectHrManager(staff: StaffOption) {
        val autoEmail = repository.getEmployeeEmail(staff.id) ?: staff.email
        updateForm {
            it.copy(
                hrManagerId = staff.id,
                hrManagerName = staff.fullName,
                email = autoEmail,
            )
        }
    }

    /**
     * Добавляет файл вложения после проверки формата и размера (до 10 МБ).
     */
    fun attachFile(fileName: String, sizeBytes: Long, mimeType: String, bytes: ByteArray) {
        val error = validator.validateFile(fileName, sizeBytes)
        if (error != null) {
            AppLogger.error("VacancyForm", "Отклонён файл вложения", "$fileName: $error")
            formState = formState.copy(fileError = error)
            return
        }
        val attachment = VacancyAttachment(
            id = UUID.randomUUID().toString(),
            fileName = fileName,
            sizeBytes = sizeBytes,
            mimeType = mimeType,
            bytes = bytes,
        )
        formState = formState.copy(
            files = formState.files + attachment,
            fileError = null,
            hasUnsavedChanges = true,
        )
    }

    fun removeFile(fileId: String) {
        formState = formState.copy(
            files = formState.files.filterNot { it.id == fileId },
            fileError = null,
            hasUnsavedChanges = true,
        )
    }

    fun isCurrentStepValid(): Boolean {
        val s = formState
        return when (s.currentStep) {
            1 -> validator.validateTitle(s.title) == null &&
                validator.validateOpenDate(s.openDate) == null &&
                validator.validatePosition(s.position) == null &&
                validator.validateSalary(s.salary) == null &&
                validator.validateRequiredCount(s.requiredCount) == null
            2 -> validator.validateDescription(s.description) == null &&
                validator.validateOptionalLongText(s.conditions) == null &&
                validator.validateOptionalLongText(s.requirements) == null &&
                validator.validateOptionalLongText(s.techQuestions) == null &&
                validator.validateOptionalLongText(s.testTask) == null &&
                s.fileError == null
            else -> validator.validateEmail(s.email) == null
        }
    }

    fun nextStep() {
        formState = revalidate(formState)
        if (isCurrentStepValid() && formState.currentStep < 3) {
            formState = formState.copy(currentStep = formState.currentStep + 1)
        }
    }

    fun prevStep() {
        if (formState.currentStep > 1) {
            formState = formState.copy(currentStep = formState.currentStep - 1)
        }
    }

    /**
     * Сохраняет новую или отредактированную вакансию.
     */
    fun submitForm(onSuccess: () -> Unit) {
        val checked = revalidate(formState)
        formState = checked
        if (!isCurrentStepValid()) return

        formState = checked.copy(isSaving = true, submitError = null)
        val existing = selectedVacancy
        val vacancy = Vacancy(
            id = checked.editingVacancyId.orEmpty(),
            title = checked.title.trim(),
            department = checked.department.trim(),
            openDate = checked.openDate.trim(),
            position = checked.position.trim(),
            salary = checked.salary.trim(),
            isPublic = checked.isPublic,
            requiredCount = checked.requiredCount.trim().toIntOrNull() ?: 1,
            experience = checked.experience.trim(),
            city = checked.city.trim(),
            status = existing?.status ?: "Открыта",
            applicantsCount = existing?.applicantsCount ?: 0,
            hasLinkedEvents = existing?.hasLinkedEvents ?: false,
            description = checked.description.trim(),
            conditions = checked.conditions.trim(),
            requirements = checked.requirements.trim(),
            techQuestions = checked.techQuestions.trim(),
            testTask = checked.testTask.trim(),
            hrManagerId = checked.hrManagerId,
            hrManagerName = checked.hrManagerName,
            phone = checked.phone.trim(),
            email = checked.email.trim(),
            responsible = checked.responsible.trim(),
            files = checked.files,
        )

        val result = if (checked.isEditMode) {
            repository.updateVacancy(vacancy)
        } else {
            repository.createVacancy(vacancy)
        }

        when (result) {
            is VacancyOperationResult.Success -> {
                val msg = if (checked.isEditMode) "Вакансия обновлена" else "Вакансия успешно создана"
                selectedVacancy = result.data
                formState = checked.copy(isSaving = false, hasUnsavedChanges = false)
                listState = listState.copy(snackbarMessage = msg)
                loadVacancies(page = 1)
                onSuccess()
            }
            is VacancyOperationResult.Error -> {
                formState = checked.copy(isSaving = false, submitError = result.message)
            }
        }
    }

    private fun revalidate(s: VacancyFormUiState): VacancyFormUiState {
        val longErr = validator.validateOptionalLongText(s.conditions)
            ?: validator.validateOptionalLongText(s.requirements)
            ?: validator.validateOptionalLongText(s.techQuestions)
            ?: validator.validateOptionalLongText(s.testTask)
        return s.copy(
            titleError = if (s.title.isNotEmpty()) validator.validateTitle(s.title) else null,
            openDateError = if (s.openDate.isNotEmpty()) validator.validateOpenDate(s.openDate) else null,
            positionError = if (s.position.isNotEmpty()) validator.validatePosition(s.position) else null,
            salaryError = if (s.salary.isNotEmpty()) validator.validateSalary(s.salary) else null,
            requiredCountError = if (s.requiredCount.isNotEmpty()) validator.validateRequiredCount(s.requiredCount) else null,
            descriptionError = if (s.description.isNotEmpty()) validator.validateDescription(s.description) else null,
            longTextError = longErr,
            emailError = validator.validateEmail(s.email),
        )
    }
}
