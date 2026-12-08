package com.fnch.hrconnect.domain.repository

import android.graphics.Bitmap
import com.fnch.hrconnect.domain.model.Applicant
import com.fnch.hrconnect.domain.model.PagedResult
import com.fnch.hrconnect.domain.model.VacancyOperationResult

/**
 * Описание назначения класса: Интерфейс репозитория соискателей (Domain, Спринт 6).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface ApplicantRepository {
    fun getApplicants(
        page: Int,
        pageSize: Int,
        searchQuery: String?,
    ): VacancyOperationResult<PagedResult<Applicant>>

    fun updateApplicantPhoto(applicantId: String, bitmap: Bitmap)
}
