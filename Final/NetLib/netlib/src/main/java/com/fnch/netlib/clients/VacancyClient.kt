package com.fnch.netlib.clients

import com.fnch.netlib.core.HttpMethod
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.MultipartFilePart
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.core.ResponseParser
import com.fnch.netlib.models.ShortItemDto
import com.fnch.netlib.models.VacancyDto
import com.fnch.netlib.models.VacancyFileDto

/**
 * Описание назначения класса: Интерфейс клиента управления вакансиями и загрузкой файлов (ISP).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface IVacancyClient {
    fun getVacancies(page: Int = 1, pageSize: Int = 50, search: String? = null): NetworkResult<List<VacancyDto>>
    fun createVacancy(vacancy: VacancyDto): NetworkResult<VacancyDto>
    fun getVacancyById(id: String): NetworkResult<VacancyDto>
    fun updateVacancy(id: String, vacancy: VacancyDto): NetworkResult<VacancyDto>
    fun deleteVacancy(id: String): NetworkResult<Unit>
    fun uploadVacancyFiles(id: String, files: List<MultipartFilePart>): NetworkResult<List<VacancyFileDto>>
    fun getShortVacancies(): NetworkResult<List<ShortItemDto>>
}

/**
 * Описание назначения класса: Реализация IVacancyClient для эндпоинтов /vacancy*.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class VacancyClient(
    httpClient: IHttpClient,
    parser: ResponseParser = ResponseParser(),
) : BaseNetClient(httpClient, parser), IVacancyClient {

    override fun getVacancies(page: Int, pageSize: Int, search: String?): NetworkResult<List<VacancyDto>> {
        val params = buildMap {
            put("page", page.toString())
            put("pageSize", pageSize.toString())
            if (!search.isNullOrBlank()) put("search", search)
        }
        return requestList("/vacancy", HttpMethod.GET, queryParams = params)
    }

    override fun createVacancy(vacancy: VacancyDto): NetworkResult<VacancyDto> =
        requestObject("/vacancy", HttpMethod.POST, VacancyDto::class.java, body = vacancy)

    override fun getVacancyById(id: String): NetworkResult<VacancyDto> =
        requestObject("/vacancy/$id", HttpMethod.GET, VacancyDto::class.java)

    override fun updateVacancy(id: String, vacancy: VacancyDto): NetworkResult<VacancyDto> =
        requestObject("/vacancy/$id", HttpMethod.PUT, VacancyDto::class.java, body = vacancy)

    override fun deleteVacancy(id: String): NetworkResult<Unit> =
        requestObject("/vacancy/$id", HttpMethod.DELETE, Unit::class.java)

    override fun uploadVacancyFiles(id: String, files: List<MultipartFilePart>): NetworkResult<List<VacancyFileDto>> {
        val req = com.fnch.netlib.core.HttpRequest(
            path = "/vacancy/$id/upload-files",
            method = HttpMethod.POST,
            multipartFiles = files,
        )
        return when (val res = httpClient.execute(req)) {
            is NetworkResult.Error -> res
            is NetworkResult.Success -> {
                if (res.data.code !in 200..299) {
                    NetworkResult.Error(com.fnch.netlib.core.ErrorHandler.mapHttpError(res.data.code, res.data.bodyString()))
                } else {
                    val type = object : com.google.gson.reflect.TypeToken<List<VacancyFileDto>>() {}.type
                    val list: List<VacancyFileDto> = parser.gson.fromJson(res.data.bodyString(), type) ?: emptyList()
                    NetworkResult.Success(list)
                }
            }
        }
    }

    override fun getShortVacancies(): NetworkResult<List<ShortItemDto>> =
        requestList("/vacancy/short", HttpMethod.GET)
}
