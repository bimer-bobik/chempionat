package com.fnch.hrconnect.presentation.navigation

/**
 * Описание назначения класса: Перечисление маршрутов навигации приложения HR Connect.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
sealed class AppRoute(val routeKey: String) {
    data object Registration : AppRoute("registration")
    data object Authorization : AppRoute("authorization")
    data object PostLoginLoading : AppRoute("post_login_loading")
    data object HrBoard : AppRoute("hr_board")
    data object Applicants : AppRoute("applicants")
    data object Vacancies : AppRoute("vacancies")
    data class VacancyDetail(val vacancyId: String) : AppRoute("vacancy_detail")
    data object VacancyCreate : AppRoute("vacancy_create")
    data class VacancyEdit(val vacancyId: String) : AppRoute("vacancy_edit")
}
