package com.fnch.hrconnect.data.storage

import android.content.Context
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.UserProfile
import com.fnch.hrconnect.domain.model.UserRole
import com.fnch.hrconnect.domain.model.UserSession
import com.fnch.hrconnect.domain.repository.ISessionStorage

/**
 * Описание назначения класса: Реализация ISessionStorage на базе SharedPreferences.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class SharedPrefsSessionStorage(context: Context) : ISessionStorage {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveSession(session: UserSession) {
        AppLogger.debug("SessionStorage", "Сохранение сессии", "user=${session.profile.email}, remember=${session.rememberMe}")
        prefs.edit()
            .putString(KEY_TOKEN, session.token)
            .putString(KEY_USER_ID, session.profile.id)
            .putString(KEY_EMAIL, session.profile.email)
            .putString(KEY_FIRST_NAME, session.profile.firstName)
            .putString(KEY_LAST_NAME, session.profile.lastName)
            .putString(KEY_ROLE, session.profile.role.apiValue)
            .putBoolean(KEY_REMEMBER, session.rememberMe)
            .putString(KEY_LAST_ROUTE, session.lastRouteKey)
            .apply()
    }

    override fun loadSession(): UserSession? {
        val remember = prefs.getBoolean(KEY_REMEMBER, false)
        val token = prefs.getString(KEY_TOKEN, null)
        if (!remember || token.isNullOrBlank()) {
            AppLogger.debug("SessionStorage", "Сохранённая сессия отсутствует или не отмечен флаг «Запомнить»")
            return null
        }
        val profile = UserProfile(
            id = prefs.getString(KEY_USER_ID, "1").orEmpty(),
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            firstName = prefs.getString(KEY_FIRST_NAME, "HR").orEmpty(),
            lastName = prefs.getString(KEY_LAST_NAME, "Менеджер").orEmpty(),
            role = UserRole.fromApi(prefs.getString(KEY_ROLE, UserRole.RECRUITER.apiValue)),
        )
        val lastRoute = prefs.getString(KEY_LAST_ROUTE, "hr_board") ?: "hr_board"
        AppLogger.info("SessionStorage", "Сессия восстановлена", "user=${profile.email}, lastRoute=$lastRoute")
        return UserSession(token = token, profile = profile, rememberMe = true, lastRouteKey = lastRoute)
    }

    override fun saveLastRoute(routeKey: String) {
        AppLogger.debug("SessionStorage", "Сохранение последнего экрана", routeKey)
        prefs.edit().putString(KEY_LAST_ROUTE, routeKey).apply()
    }

    override fun getLastRoute(): String? = prefs.getString(KEY_LAST_ROUTE, null)

    override fun clearSession() {
        AppLogger.info("SessionStorage", "Очистка сессии пользователя")
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "hr_connect_session"
        const val KEY_TOKEN = "auth_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "user_email"
        const val KEY_FIRST_NAME = "user_first_name"
        const val KEY_LAST_NAME = "user_last_name"
        const val KEY_ROLE = "user_role"
        const val KEY_REMEMBER = "remember_me"
        const val KEY_LAST_ROUTE = "last_route"
    }
}
