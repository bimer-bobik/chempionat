package com.fnch.hrconnect.data.repository

import android.graphics.Bitmap
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.Applicant
import com.fnch.hrconnect.domain.model.PagedResult
import com.fnch.hrconnect.domain.model.VacancyOperationResult
import com.fnch.hrconnect.domain.repository.ApplicantRepository
import com.fnch.netlib.clients.IApplicantClient
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.models.ApplicantDto
import com.fnch.netlib.models.ApplicantListFilterDto

/**
 * Описание назначения класса: Репозиторий соискателей поверх NetLib (IApplicantClient) с пагинацией по 50 и локальным кэшем фото.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibApplicantRepository(
    private val applicantClient: IApplicantClient,
) : ApplicantRepository {

    private val customPhotos = mutableMapOf<String, Bitmap>()

    // 55 демо-соискателей, чтобы в офлайн-режиме можно было протестировать пагинацию и кнопку «Загрузить ещё» (шаг 50).
    private val fallbackApplicants: List<Applicant> = buildList {
        val base = listOf(
            Applicant("app-1", "Иван Петров", "Москва", "Android Developer", "На рассмотрении", "+7 (916) 234-56-78", "ivan.p@mail.ru"),
            Applicant("app-2", "Мария Соколова", "Санкт-Петербург", "QA Automation", "Интервью", "+7 (921) 876-54-32", "m.sokolova@mail.ru"),
            Applicant("app-3", "Алексей Волков", "Казань", "Product Designer", "Оффер", "+7 (903) 345-67-89", "a.volkov@mail.ru"),
            Applicant("app-4", "Елена Морозова", "Москва", "Kotlin Backend", "Новый", "+7 (985) 111-22-33", "e.morozova@mail.ru"),
            Applicant("app-5", "Сергей Кузнецов", "Екатеринбург", "System Analyst", "Интервью", "+7 (912) 444-55-66", "s.kuznetsov@mail.ru"),
        )
        addAll(base)
        val cities = listOf("Москва", "Санкт-Петербург", "Казань", "Новосибирск", "Екатеринбург")
        val positions = listOf("Android Developer", "QA Engineer", "UI/UX Designer", "Backend Developer", "DevOps Engineer")
        val statuses = listOf("Новый", "На рассмотрении", "Интервью", "Тестовое", "Оффер")
        for (i in 6..55) {
            add(
                Applicant(
                    id = "app-$i",
                    fullName = "Кандидат Соискатель #$i",
                    city = cities[i % cities.size],
                    desiredPosition = positions[i % positions.size],
                    status = statuses[i % statuses.size],
                    phone = "+7 (900) ${100 + i}-${10 + (i % 89)}-${20 + (i % 79)}",
                    email = "candidate$i@mail.ru",
                ),
            )
        }
    }

    override fun getApplicants(
        page: Int,
        pageSize: Int,
        searchQuery: String?,
    ): VacancyOperationResult<PagedResult<Applicant>> {
        AppLogger.debug("ApplicantRepository", "Загрузка соискателей", "page=$page, size=$pageSize, search=$searchQuery")
        val remote = try {
            applicantClient.getApplicantList(
                ApplicantListFilterDto(page = page, pageSize = pageSize, search = searchQuery?.takeIf { it.isNotBlank() }),
            )
        } catch (ex: Exception) {
            AppLogger.error("ApplicantRepository", "Ошибка сетевого запроса соискателей", ex.message.orEmpty(), ex)
            null
        }

        val source = if (remote is NetworkResult.Success) {
            remote.data.map { it.toDomain() }
        } else {
            fallbackApplicants
        }.map { applicant ->
            customPhotos[applicant.id]?.let { applicant.copy(avatarBitmap = it) } ?: applicant
        }

        val query = searchQuery?.trim().orEmpty()
        // Поиск по всей краткой информации карточки, регистронезависимый.
        val filtered = if (query.isEmpty()) {
            source
        } else {
            source.filter { a ->
                a.fullName.contains(query, ignoreCase = true) ||
                    a.city.contains(query, ignoreCase = true) ||
                    a.desiredPosition.contains(query, ignoreCase = true) ||
                    a.status.contains(query, ignoreCase = true) ||
                    a.phone.contains(query, ignoreCase = true)
            }
        }

        val safePage = page.coerceAtLeast(1)
        val fromIndex = ((safePage - 1) * pageSize).coerceAtMost(filtered.size)
        val toIndex = (fromIndex + pageSize).coerceAtMost(filtered.size)
        return VacancyOperationResult.Success(
            PagedResult(
                items = filtered.subList(fromIndex, toIndex),
                totalCount = filtered.size,
                currentPage = safePage,
                pageSize = pageSize,
            ),
        )
    }

    override fun updateApplicantPhoto(applicantId: String, bitmap: Bitmap) {
        AppLogger.info("ApplicantRepository", "Обновление фото соискателя", "id=$applicantId, size=${bitmap.width}x${bitmap.height}")
        customPhotos[applicantId] = bitmap
    }

    private fun ApplicantDto.toDomain(): Applicant = Applicant(
        id = id,
        fullName = fullName,
        city = city.orEmpty(),
        desiredPosition = desiredPosition.orEmpty(),
        status = status ?: "Новый",
        phone = phone.orEmpty(),
        email = email.orEmpty(),
    )
}
