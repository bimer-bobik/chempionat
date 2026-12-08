package com.fnch.netlib.clients

import com.fnch.netlib.core.HttpMethod
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.core.ResponseParser
import com.fnch.netlib.models.ApplicantDto
import com.fnch.netlib.models.ApplicantListFilterDto
import com.fnch.netlib.models.EmployeeDto
import com.fnch.netlib.models.ShortItemDto

/**
 * Описание назначения класса: Интерфейс клиента работы с соискателями, сотрудниками и аватарами (ISP).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface IApplicantClient {
    fun getApplicantList(filter: ApplicantListFilterDto): NetworkResult<List<ApplicantDto>>
    fun getEmployeeById(id: String): NetworkResult<EmployeeDto>
    fun getShortStaff(): NetworkResult<List<ShortItemDto>>
    fun getUserAvatar(id: String): NetworkResult<ByteArray>
}

/**
 * Описание назначения класса: Реализация IApplicantClient для эндпоинтов /employee/... и /userAvatar.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class ApplicantClient(
    httpClient: IHttpClient,
    parser: ResponseParser = ResponseParser(),
) : BaseNetClient(httpClient, parser), IApplicantClient {

    override fun getApplicantList(filter: ApplicantListFilterDto): NetworkResult<List<ApplicantDto>> =
        requestList("/employee/applicantListBy", HttpMethod.POST, body = filter)

    override fun getEmployeeById(id: String): NetworkResult<EmployeeDto> =
        requestObject("/employee/$id", HttpMethod.GET, EmployeeDto::class.java)

    override fun getShortStaff(): NetworkResult<List<ShortItemDto>> =
        requestList("/employee/shortStaff", HttpMethod.GET)

    override fun getUserAvatar(id: String): NetworkResult<ByteArray> =
        requestObject(
            path = "/userAvatar",
            method = HttpMethod.GET,
            clazz = ByteArray::class.java,
            queryParams = mapOf("id" to id),
        )
}
