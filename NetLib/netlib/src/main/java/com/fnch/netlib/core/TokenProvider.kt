package com.fnch.netlib.core

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Описание назначения класса: Абстракция провайдера Bearer-токена авторизации.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface ITokenProvider {
    fun getToken(): String?
    fun setToken(token: String?)
}

/**
 * Описание назначения класса: Реализация хранения токена в оперативной памяти.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class InMemoryTokenProvider(initialToken: String? = null) : ITokenProvider {
    @Volatile
    private var token: String? = initialToken

    override fun getToken(): String? = token

    override fun setToken(token: String?) {
        this.token = token
    }
}

/**
 * Описание назначения класса: OkHttp-перехватчик, добавляющий заголовок Authorization: Bearer <token>.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class TokenInterceptor(private val tokenProvider: ITokenProvider) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenProvider.getToken()
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
