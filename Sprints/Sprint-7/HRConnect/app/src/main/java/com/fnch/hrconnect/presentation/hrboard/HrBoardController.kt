package com.fnch.hrconnect.presentation.hrboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.BoardCandidateCard
import com.fnch.hrconnect.domain.model.DictionaryItem
import com.fnch.hrconnect.domain.model.HrBoardFilter
import com.fnch.hrconnect.domain.model.StaffOption
import com.fnch.hrconnect.domain.model.VacancyOperationResult
import com.fnch.hrconnect.domain.repository.HrBoardRepository

/**
 * Описание назначения класса: Состояние UI раздела «HR доска» (Спринт 7).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class HrBoardUiState(
    val items: List<BoardCandidateCard> = emptyList(),
    val totalCount: Int = 0,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val searchInput: String = "",
    val filter: HrBoardFilter = HrBoardFilter(),
    val isLoading: Boolean = false,
    val snackbarMessage: String? = null,
    val vacancies: List<DictionaryItem> = emptyList(),
    val candidateStatuses: List<DictionaryItem> = emptyList(),
    val departments: List<DictionaryItem> = emptyList(),
    val cities: List<DictionaryItem> = emptyList(),
    val removeStatuses: List<DictionaryItem> = emptyList(),
    val hrStaff: List<StaffOption> = emptyList(),
)

/**
 * Описание назначения класса: Состояние карточки соискателя на HR доске с отслеживанием изменений.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class BoardCardDetailState(
    val card: BoardCandidateCard? = null,
    val initialStatus: String = "",
    val currentStatus: String = "",
    val selectedStatusId: String? = null,
    val initialHrId: String? = null,
    val currentHrId: String? = null,
    val currentHrName: String? = null,
    val initialComment: String = "",
    val currentComment: String = "",
    val isSaving: Boolean = false,
) {
    val hasChanges: Boolean
        get() = currentStatus != initialStatus || currentHrId != initialHrId || currentComment != initialComment
}

/**
 * Описание назначения класса: Контроллер раздела «HR доска» (главная, фильтры, карточка, удаление).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class HrBoardController(
    private val repository: HrBoardRepository,
) {

    var boardState: HrBoardUiState by mutableStateOf(HrBoardUiState())
        private set

    var cardDetailState: BoardCardDetailState by mutableStateOf(BoardCardDetailState())
        private set

    fun loadInitial() {
        boardState = boardState.copy(
            vacancies = repository.getHiringVacancies(),
            candidateStatuses = repository.getCandidateStatuses(),
            departments = repository.getDepartments(),
            cities = repository.getCities(),
            removeStatuses = repository.getRemoveStatuses(),
            hrStaff = repository.getHrStaff(),
        )
        loadBoard(page = 1)
    }

    fun loadBoard(page: Int = boardState.currentPage) {
        boardState = boardState.copy(isLoading = true)
        when (
            val result = repository.getBoardCandidates(
                page = page,
                pageSize = AppConfig.DEFAULT_PAGE_SIZE,
                searchFio = boardState.searchInput,
                filter = boardState.filter,
            )
        ) {
            is VacancyOperationResult.Success -> {
                boardState = boardState.copy(
                    items = result.data.items,
                    totalCount = result.data.totalCount,
                    currentPage = result.data.currentPage,
                    totalPages = result.data.totalPages,
                    isLoading = false,
                )
            }
            is VacancyOperationResult.Error -> {
                boardState = boardState.copy(isLoading = false, snackbarMessage = result.message)
            }
        }
    }

    fun onSearchChanged(query: String) {
        boardState = boardState.copy(searchInput = query)
        loadBoard(page = 1)
    }

    fun applyFilter(filter: HrBoardFilter) {
        AppLogger.info("HrBoard", "Применены фильтры HR доски", filter.toString())
        boardState = boardState.copy(filter = filter)
        loadBoard(page = 1)
    }

    fun removeFilterChip(category: String, value: String) {
        val current = boardState.filter
        val updated = when (category) {
            "Вакансия" -> current.copy(vacancies = current.vacancies - value)
            "Статус" -> current.copy(statuses = current.statuses - value)
            "Подразделение" -> current.copy(departments = current.departments - value)
            "Город" -> current.copy(cities = current.cities - value)
            else -> current
        }
        applyFilter(updated)
    }

    /**
     * Открывает карточку соискателя и дозапрашивает актуальный комментарий GET /candidates/card/comment/{cardId}.
     */
    fun openCard(card: BoardCandidateCard) {
        if (boardState.candidateStatuses.isEmpty()) loadInitial()
        val fetchedComment = repository.getCardComment(card.cardId)
        val statusId = boardState.candidateStatuses.find { it.name == card.status }?.id
        cardDetailState = BoardCardDetailState(
            card = card.copy(comment = fetchedComment),
            initialStatus = card.status,
            currentStatus = card.status,
            selectedStatusId = statusId,
            initialHrId = card.hrId,
            currentHrId = card.hrId,
            currentHrName = card.hrName,
            initialComment = fetchedComment,
            currentComment = fetchedComment,
        )
    }

    /**
     * Выбор нового статуса. Если выбрано «Не выбрано» (null), сохраняется прежний статус.
     */
    fun onStatusSelected(status: DictionaryItem?) {
        if (status == null) return
        cardDetailState = cardDetailState.copy(
            currentStatus = status.name,
            selectedStatusId = status.id,
        )
    }

    fun onHrSelected(staff: StaffOption) {
        cardDetailState = cardDetailState.copy(
            currentHrId = staff.id,
            currentHrName = staff.fullName,
        )
    }

    fun clearHr() {
        AppLogger.debug("HrBoardCard", "Нажата кнопка «Удалить HR»")
        cardDetailState = cardDetailState.copy(currentHrId = null, currentHrName = null)
    }

    fun onCommentChanged(value: String) {
        cardDetailState = cardDetailState.copy(currentComment = value)
    }

    /**
     * Сохраняет изменения карточки (PUT comment, PUT hr, PUT status).
     */
    fun saveCardChanges(onSaved: () -> Unit) {
        val detail = cardDetailState
        val card = detail.card ?: return
        if (!detail.hasChanges) return

        cardDetailState = detail.copy(isSaving = true)
        if (detail.currentComment != detail.initialComment) {
            repository.updateCardComment(card.cardId, detail.currentComment)
        }
        if (detail.currentHrId != detail.initialHrId) {
            repository.updateCardHr(card.cardId, detail.currentHrId, detail.currentHrName)
        }
        if (detail.currentStatus != detail.initialStatus) {
            val statusId = detail.selectedStatusId ?: "cst-1"
            repository.updateCandidateStatus(card.cardId, statusId, detail.currentStatus)
        }

        cardDetailState = detail.copy(isSaving = false)
        boardState = boardState.copy(snackbarMessage = "Карточка соискателя сохранена")
        loadBoard(page = boardState.currentPage)
        onSaved()
    }

    /**
     * Удаляет карточку с HR доски с указанным статусом причины (PUT /candidates/card/{cardId}).
     */
    fun removeCard(cardId: String, statusId: String, onRemoved: () -> Unit) {
        when (val result = repository.removeCardFromBoard(cardId, statusId)) {
            is VacancyOperationResult.Success -> {
                boardState = boardState.copy(snackbarMessage = "Карточка соискателя удалена с HR доски")
                loadBoard(page = 1)
                onRemoved()
            }
            is VacancyOperationResult.Error -> {
                boardState = boardState.copy(snackbarMessage = result.message)
            }
        }
    }

    fun clearSnackbar() {
        boardState = boardState.copy(snackbarMessage = null)
    }
}
