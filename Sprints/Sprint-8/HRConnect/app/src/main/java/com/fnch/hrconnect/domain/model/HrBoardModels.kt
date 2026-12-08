package com.fnch.hrconnect.domain.model

/**
 * Описание назначения класса: Доменные модели HR доски и локального AI-помощника (Спринт 7).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class BoardCandidateCard(
    val cardId: String,
    val fullName: String,
    val vacancyTitle: String,
    val createdAt: String,
    val status: String,
    val city: String,
    val direction: String,
    val hrId: String? = null,
    val hrName: String? = null,
    val comment: String = "",
)

data class HrBoardFilter(
    val vacancies: Set<String> = emptySet(),
    val statuses: Set<String> = emptySet(),
    val departments: Set<String> = emptySet(),
    val cities: Set<String> = emptySet(),
) {
    val activeChips: List<Pair<String, String>>
        get() = buildList {
            vacancies.forEach { add("Вакансия" to it) }
            statuses.forEach { add("Статус" to it) }
            departments.forEach { add("Подразделение" to it) }
            cities.forEach { add("Город" to it) }
        }

    val isActive: Boolean get() = activeChips.isNotEmpty()
}

data class AiChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
)
