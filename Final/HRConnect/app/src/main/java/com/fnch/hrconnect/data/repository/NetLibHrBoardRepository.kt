package com.fnch.hrconnect.data.repository

import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.BoardCandidateCard
import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.HrBoardFilter
import com.fnch.hrconnect.domain.model.PagedResult
import com.fnch.hrconnect.domain.model.StaffOption
import com.fnch.hrconnect.domain.model.VacancyOperationResult
import com.fnch.hrconnect.domain.repository.HrBoardRepository
import com.fnch.netlib.clients.IApplicantClient
import com.fnch.netlib.clients.ICandidateCardClient
import com.fnch.netlib.clients.IHiringDictionaryClient
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.models.CandidateCardDto
import com.fnch.netlib.models.CommentDto
import com.fnch.netlib.models.RemoveCardDto
import com.fnch.netlib.models.UpdateHrDto
import com.fnch.netlib.models.UpdateStatusDto

/**
 * Описание назначения класса: Репозиторий HR доски поверх NetLib с кэшированием справочников (Спринт 7).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibHrBoardRepository(
    private val cardClient: ICandidateCardClient,
    private val dictionaryClient: IHiringDictionaryClient,
    private val applicantClient: IApplicantClient,
) : HrBoardRepository {

    private val localCards = mutableListOf(
        BoardCandidateCard(
            cardId = "card-1",
            fullName = "Иван Петров",
            vacancyTitle = "Senior Android Developer (Kotlin / Compose)",
            createdAt = "04.12.2026",
            status = "Техническое интервью",
            city = "Москва",
            direction = "Мобильная разработка",
            hrId = "hr-1",
            hrName = "Анна Смирнова",
            comment = "Отличный опыт с Jetpack Compose и Clean Architecture. Запланирован финал.",
        ),
        BoardCandidateCard(
            cardId = "card-2",
            fullName = "Мария Соколова",
            vacancyTitle = "QA Automation Engineer",
            createdAt = "05.12.2026",
            status = "Тестовое задание",
            city = "Санкт-Петербург",
            direction = "Обеспечение качества",
            hrId = "hr-2",
            hrName = "Дмитрий Козлов",
            comment = "Отправлено тестовое задание, срок сдачи 10.12.2026.",
        ),
        BoardCandidateCard(
            cardId = "card-3",
            fullName = "Алексей Волков",
            vacancyTitle = "Product Designer (UI/UX)",
            createdAt = "06.12.2026",
            status = "Оффер",
            city = "Казань",
            direction = "Дизайн и UX",
            hrId = "hr-1",
            hrName = "Анна Смирнова",
            comment = "Оффер согласован с руководителем отдела.",
        ),
        BoardCandidateCard(
            cardId = "card-4",
            fullName = "Елена Морозова",
            vacancyTitle = "Senior Android Developer (Kotlin / Compose)",
            createdAt = "07.12.2026",
            status = "Скрининг резюме",
            city = "Москва",
            direction = "Мобильная разработка",
            hrId = null,
            hrName = null,
            comment = "Требуется созвон по зарплатным ожиданиям.",
        ),
    )

    private var cachedVacancies: List<DictionaryItem>? = null
    private var cachedCandidateStatuses: List<DictionaryItem>? = null
    private var cachedDepartments: List<DictionaryItem>? = null
    private var cachedCities: List<DictionaryItem>? = null
    private var cachedRemoveStatuses: List<DictionaryItem>? = null
    private var cachedStaff: List<StaffOption>? = null

    override fun getBoardCandidates(
        page: Int,
        pageSize: Int,
        searchFio: String?,
        filter: HrBoardFilter,
    ): VacancyOperationResult<PagedResult<BoardCandidateCard>> {
        AppLogger.debug("HrBoardRepository", "Загрузка HR доски", "page=$page, search=$searchFio")
        val remote = try {
            cardClient.getBoardCandidates(page = page, pageSize = pageSize, search = searchFio)
        } catch (_: Exception) {
            null
        }

        val source = if (remote is NetworkResult.Success) {
            remote.data.map { it.toDomain() }
        } else {
            localCards.toList()
        }

        val q = searchFio?.trim().orEmpty()
        val filtered = source.filter { card ->
            val matchFio = q.isEmpty() || card.fullName.contains(q, ignoreCase = true)
            val matchVac = filter.vacancies.isEmpty() || filter.vacancies.contains(card.vacancyTitle)
            val matchStatus = filter.statuses.isEmpty() || filter.statuses.contains(card.status)
            val matchDep = filter.departments.isEmpty() || filter.departments.contains(card.direction)
            val matchCity = filter.cities.isEmpty() || filter.cities.contains(card.city)
            matchFio && matchVac && matchStatus && matchDep && matchCity
        }

        val safePage = page.coerceAtLeast(1)
        val from = ((safePage - 1) * pageSize).coerceAtMost(filtered.size)
        val to = (from + pageSize).coerceAtMost(filtered.size)
        return VacancyOperationResult.Success(
            PagedResult(
                items = filtered.subList(from, to),
                totalCount = filtered.size,
                currentPage = safePage,
                pageSize = pageSize,
            ),
        )
    }

    override fun getCardComment(cardId: String): String {
        AppLogger.debug("HrBoardRepository", "Дозапрос комментария карточки", cardId)
        val remote = try {
            cardClient.getCardComment(cardId).getOrNull()?.comment
        } catch (_: Exception) {
            null
        }
        return remote ?: localCards.find { it.cardId == cardId }?.comment.orEmpty()
    }

    override fun updateCardComment(cardId: String, comment: String): VacancyOperationResult<Unit> {
        AppLogger.info("HrBoardRepository", "Сохранение комментария карточки", cardId)
        try {
            cardClient.updateCardComment(cardId, CommentDto(comment))
        } catch (_: Exception) {
        }
        val idx = localCards.indexOfFirst { it.cardId == cardId }
        if (idx >= 0) {
            localCards[idx] = localCards[idx].copy(comment = comment)
        }
        return VacancyOperationResult.Success(Unit)
    }

    override fun updateCardHr(cardId: String, hrId: String?, hrName: String?): VacancyOperationResult<Unit> {
        AppLogger.info("HrBoardRepository", "Обновление HR карточки", "cardId=$cardId, hrId=$hrId")
        try {
            cardClient.updateCardHr(cardId, UpdateHrDto(hrId))
        } catch (_: Exception) {
        }
        val idx = localCards.indexOfFirst { it.cardId == cardId }
        if (idx >= 0) {
            localCards[idx] = localCards[idx].copy(hrId = hrId, hrName = hrName)
        }
        return VacancyOperationResult.Success(Unit)
    }

    override fun updateCandidateStatus(cardId: String, statusId: String, statusName: String): VacancyOperationResult<Unit> {
        AppLogger.info("HrBoardRepository", "Обновление статуса кандидата", "cardId=$cardId, status=$statusName")
        try {
            cardClient.updateCandidateStatus(UpdateStatusDto(applicantId = cardId, statusId = statusId))
        } catch (_: Exception) {
        }
        val idx = localCards.indexOfFirst { it.cardId == cardId }
        if (idx >= 0) {
            localCards[idx] = localCards[idx].copy(status = statusName)
        }
        return VacancyOperationResult.Success(Unit)
    }

    override fun removeCardFromBoard(cardId: String, statusId: String): VacancyOperationResult<Unit> {
        AppLogger.info("HrBoardRepository", "Удаление карточки с HR доски", "cardId=$cardId, reasonStatusId=$statusId")
        try {
            cardClient.removeCardFromBoard(cardId, RemoveCardDto(statusId))
        } catch (_: Exception) {
        }
        localCards.removeAll { it.cardId == cardId }
        return VacancyOperationResult.Success(Unit)
    }

    override fun getHiringVacancies(): List<DictionaryItem> {
        cachedVacancies?.let { return it }
        val loaded = (try { dictionaryClient.getHiringVacancies() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.name) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("vac-101", "Senior Android Developer (Kotlin / Compose)"),
                DictionaryItem("vac-102", "QA Automation Engineer"),
                DictionaryItem("vac-103", "Product Designer (UI/UX)"),
            )
        cachedVacancies = loaded
        return loaded
    }

    override fun getCandidateStatuses(): List<DictionaryItem> {
        cachedCandidateStatuses?.let { return it }
        val loaded = (try { dictionaryClient.getCandidateStatuses() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.title) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("cst-1", "Скрининг резюме"),
                DictionaryItem("cst-2", "Тестовое задание"),
                DictionaryItem("cst-3", "Техническое интервью"),
                DictionaryItem("cst-4", "Оффер"),
            )
        cachedCandidateStatuses = loaded
        return loaded
    }

    override fun getDepartments(): List<DictionaryItem> {
        cachedDepartments?.let { return it }
        val loaded = (try { dictionaryClient.getDepartments() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.title) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("dep-1", "Мобильная разработка"),
                DictionaryItem("dep-2", "Обеспечение качества"),
                DictionaryItem("dep-3", "Дизайн и UX"),
            )
        cachedDepartments = loaded
        return loaded
    }

    override fun getCities(): List<DictionaryItem> {
        cachedCities?.let { return it }
        val loaded = (try { dictionaryClient.getCities() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.title) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("city-1", "Москва"),
                DictionaryItem("city-2", "Санкт-Петербург"),
                DictionaryItem("city-3", "Казань"),
            )
        cachedCities = loaded
        return loaded
    }

    override fun getRemoveStatuses(): List<DictionaryItem> {
        cachedRemoveStatuses?.let { return it }
        val loaded = (try { dictionaryClient.getStatuses() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.title) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("rm-1", "Отказ кандидата"),
                DictionaryItem("rm-2", "Отказ компании"),
                DictionaryItem("rm-3", "Принят на работу"),
                DictionaryItem("rm-4", "Кадровый резерв"),
            )
        cachedRemoveStatuses = loaded
        return loaded
    }

    override fun getHrStaff(): List<StaffOption> {
        cachedStaff?.let { return it }
        val loaded = (try { applicantClient.getShortStaff() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { StaffOption(it.id, it.name) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                StaffOption("hr-1", "Анна Смирнова", "a.smirnova@hrconnect.ru"),
                StaffOption("hr-2", "Дмитрий Козлов", "d.kozlov@hrconnect.ru"),
                StaffOption("hr-3", "Ольга Новикова", "o.novikova@hrconnect.ru"),
            )
        cachedStaff = loaded
        return loaded
    }

    private fun CandidateCardDto.toDomain(): BoardCandidateCard = BoardCandidateCard(
        cardId = cardId,
        fullName = fullName,
        vacancyTitle = vacancyTitle,
        createdAt = createdAt.orEmpty(),
        status = status ?: "Скрининг резюме",
        city = city.orEmpty(),
        direction = direction.orEmpty(),
        hrId = hrId,
        comment = comment.orEmpty(),
    )
}
