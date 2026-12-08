package com.fnch.netlib.clients

import com.fnch.netlib.core.HttpMethod
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.ITokenProvider
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.core.ResponseParser
import com.fnch.netlib.models.AuthRequestDto
import com.fnch.netlib.models.AuthResponseDto
import com.fnch.netlib.models.RegisterRequestDto
import com.fnch.netlib.models.UserProfileDto

/**
 * Описание назначения класса: Интерфейс клиента авторизации, регистрации и профиля (ISP).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface IAuthClient {
    fun login(request: AuthRequestDto): NetworkResult<AuthResponseDto>
    fun register(request: RegisterRequestDto): NetworkResult<AuthResponseDto>
    fun getProfileByToken(): NetworkResult<UserProfileDto>
    fun logout(): NetworkResult<Unit>
}

/**
 * Описание назначения класса: Реализация IAuthClient для работы с эндпоинтами /auth, /register, /auth/profileByToken, /logout.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class AuthClient(
    httpClient: IHttpClient,
    private val tokenProvider: ITokenProvider,
    parser: ResponseParser = ResponseParser(),
) : BaseNetClient(httpClient, parser), IAuthClient {

    override fun login(request: AuthRequestDto): NetworkResult<AuthResponseDto> {
        val result = requestObject("/auth", HttpMethod.POST, AuthResponseDto::class.java, body = request)
        if (result is NetworkResult.Success) {
            tokenProvider.setToken(result.data.token)
        }
        return result
    }

    override fun register(request: RegisterRequestDto): NetworkResult<AuthResponseDto> =
        requestObject("/register", HttpMethod.POST, AuthResponseDto::class.java, body = request)

    override fun getProfileByToken(): NetworkResult<UserProfileDto> =
        requestObject("/auth/profileByToken", HttpMethod.GET, UserProfileDto::class.java)

    override fun logout(): NetworkResult<Unit> {
        val result = requestObject("/logout", HttpMethod.GET, Unit::class.java)
        if (result is NetworkResult.Success) {
            tokenProvider.setToken(null)
        }
        return result
    }
}
