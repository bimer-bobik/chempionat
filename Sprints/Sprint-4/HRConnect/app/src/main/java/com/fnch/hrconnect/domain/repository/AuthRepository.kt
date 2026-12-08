package com.fnch.hrconnect.domain.repository

import com.fnch.hrconnect.domain.model.AuthResult
import com.fnch.hrconnect.domain.model.UserSession

/**
 * Описание назначения класса: Интерфейс репозитория авторизации и управления сессией (Domain).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface AuthRepository {
    fun login(email: String, password: String): AuthResult
    fun logout()
}

/**
 * Описание назначения класса: Абстракция локального хранилища сессии и последнего открытого экрана.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface ISessionStorage {
    fun saveSession(session: UserSession)
    fun loadSession(): UserSession?
    fun saveLastRoute(routeKey: String)
    fun getLastRoute(): String?
    fun clearSession()
}
