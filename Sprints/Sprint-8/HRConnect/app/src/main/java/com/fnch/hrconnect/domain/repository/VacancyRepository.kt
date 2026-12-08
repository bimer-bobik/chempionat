package com.fnch.hrconnect.domain.repository

import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.PagedResult
import com.fnch.hrconnect.domain.model.StaffOption
import com.fnch.hrconnect.domain.model.Vacancy
import com.fnch.hrconnect.domain.model.VacancyFilter
import com.fnch.hrconnect.domain.model.VacancyOperationResult

/**
 * Описание назначения класса: Интерфейс репозитория вакансий и справочников найма (Domain).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface VacancyRepository {
    fun getVacancies(
        page: Int,
        pageSize: Int,
        searchQuery: String?,
        filter: VacancyFilter,
    ): VacancyOperationResult<PagedResult<Vacancy>>

    fun getVacancyById(id: String): VacancyOperationResult<Vacancy>
    fun createVacancy(vacancy: Vacancy): VacancyOperationResult<Vacancy>
    fun updateVacancy(vacancy: Vacancy): VacancyOperationResult<Vacancy>
    fun deleteVacancy(id: String): VacancyOperationResult<Unit>

    fun getDepartments(): List<DictionaryItem>
    fun getPositions(): List<DictionaryItem>
    fun getCities(): List<DictionaryItem>
    fun getStatuses(): List<DictionaryItem>
    fun getHrManagers(): List<StaffOption>
    fun getEmployeeEmail(employeeId: String): String?
}
