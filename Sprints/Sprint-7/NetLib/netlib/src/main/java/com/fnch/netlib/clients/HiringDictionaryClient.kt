package com.fnch.netlib.clients

import com.fnch.netlib.core.HttpMethod
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.core.ResponseParser
import com.fnch.netlib.models.DictionaryItemDto
import com.fnch.netlib.models.ShortItemDto

/**
 * Описание назначения класса: Интерфейс клиента справочников и списков найма (ISP).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface IHiringDictionaryClient {
    fun getDepartments(): NetworkResult<List<DictionaryItemDto>>
    fun getPositions(): NetworkResult<List<DictionaryItemDto>>
    fun getHiringVacancies(): NetworkResult<List<ShortItemDto>>
    fun getCities(): NetworkResult<List<DictionaryItemDto>>
    fun getStatuses(): NetworkResult<List<DictionaryItemDto>>
    fun getCandidateStatuses(): NetworkResult<List<DictionaryItemDto>>
}

/**
 * Описание назначения класса: Реализация IHiringDictionaryClient для эндпоинтов /hiring/... и /dictionary/....
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class HiringDictionaryClient(
    httpClient: IHttpClient,
    parser: ResponseParser = ResponseParser(),
) : BaseNetClient(httpClient, parser), IHiringDictionaryClient {

    override fun getDepartments(): NetworkResult<List<DictionaryItemDto>> =
        requestList("/hiring/departments", HttpMethod.GET)

    override fun getPositions(): NetworkResult<List<DictionaryItemDto>> =
        requestList("/hiring/positions", HttpMethod.GET)

    override fun getHiringVacancies(): NetworkResult<List<ShortItemDto>> =
        requestList("/hiring/vacancies", HttpMethod.GET)

    override fun getCities(): NetworkResult<List<DictionaryItemDto>> =
        requestList("/dictionary/city", HttpMethod.GET)

    override fun getStatuses(): NetworkResult<List<DictionaryItemDto>> =
        requestList("/dictionary/status", HttpMethod.GET)

    override fun getCandidateStatuses(): NetworkResult<List<DictionaryItemDto>> =
        requestList("/dictionary/candidateStatuses", HttpMethod.GET)
}
