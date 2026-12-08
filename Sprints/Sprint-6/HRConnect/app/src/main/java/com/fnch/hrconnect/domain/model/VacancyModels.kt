package com.fnch.hrconnect.domain.model

/**
 * Описание назначения класса: Доменные модели вакансий, вложений, фильтров, справочников и настроек таблицы (Спринт 5).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class VacancyAttachment(
    val id: String,
    val fileName: String,
    val sizeBytes: Long,
    val mimeType: String = "application/octet-stream",
    val bytes: ByteArray = ByteArray(0),
)

data class Vacancy(
    val id: String,
    val title: String,
    val department: String = "",
    val openDate: String = "",
    val position: String = "",
    val salary: String = "",
    val isPublic: Boolean = false,
    val requiredCount: Int = 1,
    val experience: String = "",
    val city: String = "",
    val status: String = "Открыта",
    val applicantsCount: Int = 0,
    val hasLinkedEvents: Boolean = false,
    val description: String = "",
    val conditions: String = "",
    val requirements: String = "",
    val techQuestions: String = "",
    val testTask: String = "",
    val hrManagerId: String = "",
    val hrManagerName: String = "",
    val phone: String = "",
    val email: String = "",
    val responsible: String = "",
    val files: List<VacancyAttachment> = emptyList(),
)

data class VacancyFilter(
    val department: String? = null,
    val city: String? = null,
    val status: String? = null,
    val onlyPublic: Boolean = false,
) {
    val isActive: Boolean
        get() = !department.isNullOrBlank() || !city.isNullOrBlank() || !status.isNullOrBlank() || onlyPublic
}

data class VacancyColumnConfig(
    val showDepartment: Boolean = true,
    val showCity: Boolean = true,
    val showSalary: Boolean = true,
    val showStatus: Boolean = true,
    val showApplicantsCount: Boolean = true,
    val showOpenDate: Boolean = false,
)

data class DictionaryItem(
    val id: String,
    val name: String,
)

data class StaffOption(
    val id: String,
    val fullName: String,
    val email: String = "",
)

data class PagedResult<T>(
    val items: List<T>,
    val totalCount: Int,
    val currentPage: Int,
    val pageSize: Int,
) {
    val totalPages: Int
        get() = if (totalCount <= 0) 1 else ((totalCount + pageSize - 1) / pageSize)
}

sealed class VacancyOperationResult<out T> {
    data class Success<T>(val data: T) : VacancyOperationResult<T>()
    data class Error(val message: String) : VacancyOperationResult<Nothing>()
}
