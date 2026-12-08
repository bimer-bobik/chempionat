package com.fnch.hrconnect.domain.repository

import com.fnch.hrconnect.domain.model.BoardCandidateCard
import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.HrBoardFilter
import com.fnch.hrconnect.domain.model.PagedResult
import com.fnch.hrconnect.domain.model.StaffOption
import com.fnch.hrconnect.domain.model.VacancyOperationResult

/**
 * Описание назначения класса: Интерфейс репозитория HR доски (Domain, Спринт 7).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface HrBoardRepository {
    fun getBoardCandidates(
        page: Int,
        pageSize: Int,
        searchFio: String?,
        filter: HrBoardFilter,
    ): VacancyOperationResult<PagedResult<BoardCandidateCard>>

    fun getCardComment(cardId: String): String
    fun updateCardComment(cardId: String, comment: String): VacancyOperationResult<Unit>
    fun updateCardHr(cardId: String, hrId: String?, hrName: String?): VacancyOperationResult<Unit>
    fun updateCandidateStatus(cardId: String, statusId: String, statusName: String): VacancyOperationResult<Unit>
    fun removeCardFromBoard(cardId: String, statusId: String): VacancyOperationResult<Unit>

    fun getHiringVacancies(): List<DictionaryItem>
    fun getCandidateStatuses(): List<DictionaryItem>
    fun getDepartments(): List<DictionaryItem>
    fun getCities(): List<DictionaryItem>
    fun getRemoveStatuses(): List<DictionaryItem>
    fun getHrStaff(): List<StaffOption>
}

/**
 * Описание назначения класса: Абстракция локального AI-движка (on-device inference, без сетевых запросов).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface IOnDeviceAiEngine {
    fun isDeviceSupported(): Boolean
    fun getHardwareNotice(): String?
    suspend fun generateReply(prompt: String): String
}
