package com.fnch.hrconnect.data.repository

import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.PagedResult
import com.fnch.hrconnect.domain.model.StaffOption
import com.fnch.hrconnect.domain.model.Vacancy
import com.fnch.hrconnect.domain.model.VacancyAttachment
import com.fnch.hrconnect.domain.model.VacancyFilter
import com.fnch.hrconnect.domain.model.VacancyOperationResult
import com.fnch.hrconnect.domain.repository.VacancyRepository
import com.fnch.netlib.clients.IApplicantClient
import com.fnch.netlib.clients.IHiringDictionaryClient
import com.fnch.netlib.clients.IVacancyClient
import com.fnch.netlib.core.MultipartFilePart
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.models.VacancyDto
import java.util.UUID

/**
 * Описание назначения класса: Репозиторий вакансий поверх NetLib с кэшем справочников, пагинацией и офлайн-демо набором.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibVacancyRepository(
    private val vacancyClient: IVacancyClient,
    private val applicantClient: IApplicantClient,
    private val dictionaryClient: IHiringDictionaryClient,
) : VacancyRepository {

    private val localVacancies = mutableListOf(
        Vacancy(
            id = "vac-101",
            title = "Senior Android Developer (Kotlin / Compose)",
            department = "Мобильная разработка",
            openDate = "01.12.2026",
            position = "Разработчик Android",
            salary = "280 000 - 340 000 ₽",
            isPublic = true,
            requiredCount = 2,
            experience = "От 3 лет",
            city = "Москва",
            status = "Открыта",
            applicantsCount = 5,
            hasLinkedEvents = true,
            description = "Разработка и развитие мобильного приложения HR Connect на Kotlin и Jetpack Compose.",
            conditions = "Гибридный график, ДМС, современная техника, квартальные премии.",
            requirements = "Kotlin, Jetpack Compose, Clean Architecture, Coroutines, OkHttp, Gradle.",
            techQuestions = "Жизненный цикл Composable, разница между remember и rememberSaveable, принципы SOLID.",
            testTask = "Реализовать экран списка вакансий с пагинацией и фильтрацией.",
            hrManagerId = "hr-1",
            hrManagerName = "Анна Смирнова",
            phone = "+7 (999) 123-45-67",
            email = "a.smirnova@hrconnect.ru",
            responsible = "Алексей Волков",
            files = listOf(VacancyAttachment("f-1", "android_test_task.pdf", 245_000L, "application/pdf")),
        ),
        Vacancy(
            id = "vac-102",
            title = "QA Automation Engineer",
            department = "Обеспечение качества",
            openDate = "03.12.2026",
            position = "Инженер по тестированию",
            salary = "190 000 - 240 000 ₽",
            isPublic = true,
            requiredCount = 1,
            experience = "От 2 лет",
            city = "Санкт-Петербург",
            status = "Открыта",
            applicantsCount = 0,
            hasLinkedEvents = false,
            description = "Автоматизация UI и API тестов для мобильной и веб-платформы.",
            conditions = "Удалённый формат, гибкое начало рабочего дня.",
            requirements = "Kotlin/Java, Espresso/Compose UI Test, REST API, Git.",
            techQuestions = "Пирамида тестирования, мокирование сетевых запросов.",
            testTask = "Написать чек-лист и 5 автотестов для формы авторизации.",
            hrManagerId = "hr-2",
            hrManagerName = "Дмитрий Козлов",
            phone = "+7 (999) 765-43-21",
            email = "d.kozlov@hrconnect.ru",
            responsible = "Елена Орлова",
        ),
        Vacancy(
            id = "vac-103",
            title = "Product Designer (UI/UX)",
            department = "Дизайн и UX",
            openDate = "05.12.2026",
            position = "Продуктовый дизайнер",
            salary = "220 000 ₽",
            isPublic = false,
            requiredCount = 1,
            experience = "От 2 лет",
            city = "Казань",
            status = "На паузе",
            applicantsCount = 2,
            hasLinkedEvents = false,
            description = "Развитие дизайн-системы UIKit в Figma, проектирование новых сценариев HR-портала.",
            conditions = "Офис или гибрид, обучение за счёт компании.",
            requirements = "Figma, дизайн-системы, Material Design 3, прототипирование.",
            hrManagerId = "hr-1",
            hrManagerName = "Анна Смирнова",
            phone = "+7 (999) 123-45-67",
            email = "a.smirnova@hrconnect.ru",
            responsible = "Мария Соколова",
        ),
    )

    private var cachedDepartments: List<DictionaryItem>? = null
    private var cachedPositions: List<DictionaryItem>? = null
    private var cachedCities: List<DictionaryItem>? = null
    private var cachedStatuses: List<DictionaryItem>? = null
    private var cachedStaff: List<StaffOption>? = null

    override fun getVacancies(
        page: Int,
        pageSize: Int,
        searchQuery: String?,
        filter: VacancyFilter,
    ): VacancyOperationResult<PagedResult<Vacancy>> {
        AppLogger.debug("VacancyRepository", "Загрузка списка вакансий", "page=$page, size=$pageSize, search=$searchQuery")
        val remote = try {
            vacancyClient.getVacancies(page = page, pageSize = pageSize, search = searchQuery)
        } catch (ex: Exception) {
            AppLogger.error("VacancyRepository", "Сбой сетевого запроса вакансий", ex.message.orEmpty(), ex)
            null
        }

        val sourceList = if (remote is NetworkResult.Success) {
            remote.data.map { it.toDomain() }
        } else {
            localVacancies.toList()
        }

        val filtered = applySearchAndFilter(sourceList, searchQuery, filter)
        val safePage = page.coerceAtLeast(1)
        val fromIndex = ((safePage - 1) * pageSize).coerceAtMost(filtered.size)
        val toIndex = (fromIndex + pageSize).coerceAtMost(filtered.size)
        val pageItems = filtered.subList(fromIndex, toIndex)

        return VacancyOperationResult.Success(
            PagedResult(
                items = pageItems,
                totalCount = filtered.size,
                currentPage = safePage,
                pageSize = pageSize,
            ),
        )
    }

    override fun getVacancyById(id: String): VacancyOperationResult<Vacancy> {
        AppLogger.debug("VacancyRepository", "Загрузка вакансии по ID", id)
        val remote = try {
            vacancyClient.getVacancyById(id)
        } catch (_: Exception) {
            null
        }
        if (remote is NetworkResult.Success) {
            return VacancyOperationResult.Success(remote.data.toDomain())
        }
        val local = localVacancies.find { it.id == id }
        return if (local != null) {
            VacancyOperationResult.Success(local)
        } else {
            VacancyOperationResult.Error("Вакансия с ID $id не найдена")
        }
    }

    override fun createVacancy(vacancy: Vacancy): VacancyOperationResult<Vacancy> {
        AppLogger.info("VacancyRepository", "Создание вакансии", vacancy.title)
        val newId = vacancy.id.ifBlank { "vac-${UUID.randomUUID().toString().take(6)}" }
        val toSave = vacancy.copy(id = newId)

        val remote = try {
            vacancyClient.createVacancy(toSave.toDto())
        } catch (_: Exception) {
            null
        }

        val saved = if (remote is NetworkResult.Success) {
            val domain = remote.data.toDomain().copy(files = toSave.files)
            uploadAttachments(domain.id, toSave.files)
            domain
        } else {
            localVacancies.add(0, toSave)
            toSave
        }
        return VacancyOperationResult.Success(saved)
    }

    override fun updateVacancy(vacancy: Vacancy): VacancyOperationResult<Vacancy> {
        AppLogger.info("VacancyRepository", "Обновление вакансии", "${vacancy.id} / ${vacancy.title}")
        val remote = try {
            vacancyClient.updateVacancy(vacancy.id, vacancy.toDto())
        } catch (_: Exception) {
            null
        }

        if (remote is NetworkResult.Success) {
            uploadAttachments(vacancy.id, vacancy.files)
            return VacancyOperationResult.Success(remote.data.toDomain().copy(files = vacancy.files))
        }

        val idx = localVacancies.indexOfFirst { it.id == vacancy.id }
        if (idx >= 0) {
            localVacancies[idx] = vacancy
            return VacancyOperationResult.Success(vacancy)
        }
        return VacancyOperationResult.Error("Не удалось обновить вакансию: запись не найдена")
    }

    override fun deleteVacancy(id: String): VacancyOperationResult<Unit> {
        AppLogger.info("VacancyRepository", "Запрос удаления вакансии", id)
        val existing = localVacancies.find { it.id == id }
        if (existing != null && (existing.applicantsCount > 0 || existing.hasLinkedEvents)) {
            val reason = "Нельзя удалить вакансию: есть откликнувшиеся соискатели (${existing.applicantsCount}) или привязанные события"
            AppLogger.error("VacancyRepository", "Удаление заблокировано бизнес-правилом", reason)
            return VacancyOperationResult.Error(reason)
        }

        val remote = try {
            vacancyClient.deleteVacancy(id)
        } catch (_: Exception) {
            null
        }
        if (remote is NetworkResult.Success) {
            localVacancies.removeAll { it.id == id }
            return VacancyOperationResult.Success(Unit)
        }
        localVacancies.removeAll { it.id == id }
        return VacancyOperationResult.Success(Unit)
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
                DictionaryItem("dep-4", "Backend-разработка"),
            )
        cachedDepartments = loaded
        return loaded
    }

    override fun getPositions(): List<DictionaryItem> {
        cachedPositions?.let { return it }
        val loaded = (try { dictionaryClient.getPositions() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.title) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("pos-1", "Разработчик Android"),
                DictionaryItem("pos-2", "Инженер по тестированию"),
                DictionaryItem("pos-3", "Продуктовый дизайнер"),
                DictionaryItem("pos-4", "Системный аналитик"),
            )
        cachedPositions = loaded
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
                DictionaryItem("city-4", "Екатеринбург"),
            )
        cachedCities = loaded
        return loaded
    }

    override fun getStatuses(): List<DictionaryItem> {
        cachedStatuses?.let { return it }
        val loaded = (try { dictionaryClient.getStatuses() } catch (_: Exception) { null })
            ?.getOrNull()
            ?.map { DictionaryItem(it.id, it.title) }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(
                DictionaryItem("st-1", "Открыта"),
                DictionaryItem("st-2", "На паузе"),
                DictionaryItem("st-3", "Закрыта"),
            )
        cachedStatuses = loaded
        return loaded
    }

    override fun getHrManagers(): List<StaffOption> {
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

    override fun getEmployeeEmail(employeeId: String): String? {
        AppLogger.debug("VacancyRepository", "Запрос email HR-менеджера", employeeId)
        val remote = try {
            applicantClient.getEmployeeById(employeeId).getOrNull()?.email
        } catch (_: Exception) {
            null
        }
        return remote ?: getHrManagers().find { it.id == employeeId }?.email
    }

    private fun uploadAttachments(vacancyId: String, files: List<VacancyAttachment>) {
        val parts = files.filter { it.bytes.isNotEmpty() }.map {
            MultipartFilePart(
                fieldName = "files",
                fileName = it.fileName,
                contentType = it.mimeType,
                bytes = it.bytes,
            )
        }
        if (parts.isNotEmpty()) {
            try {
                vacancyClient.uploadVacancyFiles(vacancyId, parts)
            } catch (ex: Exception) {
                AppLogger.error("VacancyRepository", "Ошибка загрузки файлов вакансии", ex.message.orEmpty(), ex)
            }
        }
    }

    private fun applySearchAndFilter(
        items: List<Vacancy>,
        searchQuery: String?,
        filter: VacancyFilter,
    ): List<Vacancy> {
        val query = searchQuery?.trim().orEmpty()
        return items.filter { v ->
            val matchesQuery = query.isEmpty() || v.title.contains(query, ignoreCase = true)
            val matchesDep = filter.department.isNullOrBlank() || v.department.equals(filter.department, ignoreCase = true)
            val matchesCity = filter.city.isNullOrBlank() || v.city.equals(filter.city, ignoreCase = true)
            val matchesStatus = filter.status.isNullOrBlank() || v.status.equals(filter.status, ignoreCase = true)
            val matchesPublic = !filter.onlyPublic || v.isPublic
            matchesQuery && matchesDep && matchesCity && matchesStatus && matchesPublic
        }
    }

    private fun VacancyDto.toDomain(): Vacancy = Vacancy(
        id = id,
        title = title,
        department = department.orEmpty(),
        openDate = openDate.orEmpty(),
        position = position.orEmpty(),
        salary = salary.orEmpty(),
        isPublic = isPublic,
        requiredCount = requiredCount,
        experience = experience.orEmpty(),
        city = city.orEmpty(),
        status = status,
        applicantsCount = applicantsCount,
        description = description.orEmpty(),
        conditions = conditions.orEmpty(),
        requirements = requirements.orEmpty(),
        techQuestions = technicalQuestions.orEmpty(),
        testTask = testTask.orEmpty(),
        hrManagerId = hrManagerId.orEmpty(),
        phone = phone.orEmpty(),
        email = email.orEmpty(),
        responsible = responsible.orEmpty(),
    )

    private fun Vacancy.toDto(): VacancyDto = VacancyDto(
        id = id,
        title = title,
        department = department,
        openDate = openDate,
        position = position,
        salary = salary,
        isPublic = isPublic,
        requiredCount = requiredCount,
        experience = experience,
        city = city,
        status = status,
        applicantsCount = applicantsCount,
        description = description,
        conditions = conditions,
        requirements = requirements,
        technicalQuestions = techQuestions,
        testTask = testTask,
        hrManagerId = hrManagerId,
        phone = phone,
        email = email,
        responsible = responsible,
    )
}
