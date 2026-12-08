package com.fnch.hrconnect.presentation.applicants

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.fnch.hrconnect.common.AppConfig
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.Applicant
import com.fnch.hrconnect.domain.model.VacancyOperationResult
import com.fnch.hrconnect.domain.repository.ApplicantRepository

/**
 * Описание назначения класса: Состояние UI экрана «Соискатели. Главная» (Спринт 6).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class ApplicantsUiState(
    val items: List<Applicant> = emptyList(),
    val totalCount: Int = 0,
    val currentPage: Int = 1,
    val searchInput: String = "",
    val appliedSearch: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
) {
    val canLoadMore: Boolean get() = items.size < totalCount && !isLoading && !isLoadingMore
}

/**
 * Описание назначения класса: Контроллер экрана «Соискатели. Главная» (поиск, подгрузка по 50, фото с камеры/галереи).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class ApplicantsController(
    private val repository: ApplicantRepository,
) {

    var state: ApplicantsUiState by mutableStateOf(ApplicantsUiState())
        private set

    fun loadFirstPage() {
        state = state.copy(isLoading = true, errorMessage = null)
        when (val result = repository.getApplicants(1, AppConfig.DEFAULT_PAGE_SIZE, state.appliedSearch)) {
            is VacancyOperationResult.Success -> {
                state = state.copy(
                    items = result.data.items,
                    totalCount = result.data.totalCount,
                    currentPage = 1,
                    isLoading = false,
                )
            }
            is VacancyOperationResult.Error -> {
                state = state.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    /**
     * Подгружает следующие 50 соискателей по кнопке «Загрузить ещё».
     */
    fun loadMore() {
        if (!state.canLoadMore) return
        val nextPage = state.currentPage + 1
        AppLogger.info("ApplicantsScreen", "Нажата кнопка «Загрузить ещё»", "page=$nextPage")
        state = state.copy(isLoadingMore = true)
        when (val result = repository.getApplicants(nextPage, AppConfig.DEFAULT_PAGE_SIZE, state.appliedSearch)) {
            is VacancyOperationResult.Success -> {
                state = state.copy(
                    items = state.items + result.data.items,
                    totalCount = result.data.totalCount,
                    currentPage = nextPage,
                    isLoadingMore = false,
                )
            }
            is VacancyOperationResult.Error -> {
                state = state.copy(isLoadingMore = false, errorMessage = result.message)
            }
        }
    }

    fun onSearchInputChanged(value: String) {
        state = state.copy(searchInput = value)
    }

    /**
     * Запускает поиск по всей краткой информации карточки при нажатии «Готово».
     */
    fun applySearch() {
        AppLogger.info("ApplicantsScreen", "Поиск соискателей", state.searchInput)
        state = state.copy(appliedSearch = state.searchInput)
        loadFirstPage()
    }

    fun onPhoneCopied(phone: String) {
        AppLogger.debug("ApplicantsScreen", "Телефон скопирован в буфер обмена", phone)
        state = state.copy(snackbarMessage = "Телефон $phone скопирован")
    }

    /**
     * Заменяет фотографию профиля соискателя (из галереи или с камеры).
     */
    fun updatePhoto(applicantId: String, bitmap: Bitmap) {
        repository.updateApplicantPhoto(applicantId, bitmap)
        state = state.copy(
            items = state.items.map { item ->
                if (item.id == applicantId) item.copy(avatarBitmap = bitmap) else item
            },
            snackbarMessage = "Фотография профиля обновлена",
        )
    }

    fun clearSnackbar() {
        state = state.copy(snackbarMessage = null)
    }
}
