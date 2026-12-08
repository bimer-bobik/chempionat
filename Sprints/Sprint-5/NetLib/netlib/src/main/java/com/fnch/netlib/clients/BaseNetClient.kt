package com.fnch.netlib.clients

import com.fnch.netlib.core.HttpMethod
import com.fnch.netlib.core.HttpRequest
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.MultipartFilePart
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.core.ResponseParser
import com.google.gson.reflect.TypeToken

/**
 * Описание назначения класса: Базовый клиент с общей логикой выполнения запросов и десериализации (DRY).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
abstract class BaseNetClient(
    protected val httpClient: IHttpClient,
    protected val parser: ResponseParser = ResponseParser(),
) {
    protected fun <T> requestObject(
        path: String,
        method: HttpMethod,
        clazz: Class<T>,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
        multipartFiles: List<MultipartFilePart> = emptyList(),
    ): NetworkResult<T> {
        val json = body?.let { parser.gson.toJson(it) }
        val req = HttpRequest(
            path = path,
            method = method,
            jsonBody = json,
            queryParams = queryParams,
            multipartFiles = multipartFiles,
        )
        return when (val res = httpClient.execute(req)) {
            is NetworkResult.Error -> res
            is NetworkResult.Success -> parser.parse(res.data, clazz)
        }
    }

    protected inline fun <reified T> requestList(
        path: String,
        method: HttpMethod = HttpMethod.GET,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
    ): NetworkResult<List<T>> {
        val json = body?.let { parser.gson.toJson(it) }
        val req = HttpRequest(path = path, method = method, jsonBody = json, queryParams = queryParams)
        return when (val res = httpClient.execute(req)) {
            is NetworkResult.Error -> res
            is NetworkResult.Success -> {
                val resp = res.data
                if (resp.code !in 200..299) {
                    NetworkResult.Error(com.fnch.netlib.core.ErrorHandler.mapHttpError(resp.code, resp.bodyString()))
                } else {
                    try {
                        val type = object : TypeToken<List<T>>() {}.type
                        val list: List<T> = parser.gson.fromJson(resp.bodyString(), type) ?: emptyList()
                        NetworkResult.Success(list)
                    } catch (ex: Exception) {
                        NetworkResult.Error(com.fnch.netlib.core.ErrorHandler.mapException(ex))
                    }
                }
            }
        }
    }
}
