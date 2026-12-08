package com.fnch.netlib.core

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Описание назначения класса: Перечисление поддерживаемых HTTP-методов.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
enum class HttpMethod {
    GET,
    POST,
    PUT,
    DELETE,
}

/**
 * Описание назначения класса: Унифицированная модель HTTP-запроса и ответа для абстракции IHttpClient.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
data class HttpRequest(
    val path: String,
    val method: HttpMethod,
    val jsonBody: String? = null,
    val queryParams: Map<String, String> = emptyMap(),
    val multipartFiles: List<MultipartFilePart> = emptyList(),
)

data class MultipartFilePart(
    val fieldName: String,
    val fileName: String,
    val contentType: String,
    val bytes: ByteArray,
)

data class HttpResponse(
    val code: Int,
    val bodyBytes: ByteArray,
) {
    fun bodyString(): String = bodyBytes.toString(Charsets.UTF_8)
}

/**
 * Описание назначения класса: Абстракция сетевого клиента (Dependency Inversion).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface IHttpClient {
    /**
     * Выполняет HTTP-запрос и возвращает сырой ответ или ошибку.
     */
    fun execute(request: HttpRequest): NetworkResult<HttpResponse>
}

/**
 * Описание назначения класса: Реализация IHttpClient на базе OkHttp с поддержкой TokenInterceptor и единых таймаутов.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class OkHttpNetworkClient(
    private val config: NetworkConfig,
    tokenProvider: ITokenProvider,
) : IHttpClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(config.connectTimeoutMs, TimeUnit.MILLISECONDS)
        .readTimeout(config.readTimeoutMs, TimeUnit.MILLISECONDS)
        .writeTimeout(config.writeTimeoutMs, TimeUnit.MILLISECONDS)
        .addInterceptor(TokenInterceptor(tokenProvider))
        .build()

    override fun execute(request: HttpRequest): NetworkResult<HttpResponse> {
        val urlBuilder = StringBuilder(config.normalizedBaseUrl())
        if (!request.path.startsWith("/")) urlBuilder.append('/')
        urlBuilder.append(request.path)
        if (request.queryParams.isNotEmpty()) {
            val query = request.queryParams.entries.joinToString("&") { (k, v) -> "$k=$v" }
            urlBuilder.append(if (request.path.contains("?")) "&" else "?").append(query)
        }
        val fullUrl = urlBuilder.toString()

        NetLogger.info("OkHttpNetworkClient", "HTTP ${request.method}", fullUrl)

        return try {
            val body = when {
                request.multipartFiles.isNotEmpty() -> {
                    val mp = MultipartBody.Builder().setType(MultipartBody.FORM)
                    request.multipartFiles.forEach { file ->
                        mp.addFormDataPart(
                            file.fieldName,
                            file.fileName,
                            file.bytes.toRequestBody(file.contentType.toMediaType()),
                        )
                    }
                    mp.build()
                }
                request.method == HttpMethod.POST || request.method == HttpMethod.PUT -> {
                    (request.jsonBody ?: "{}").toRequestBody("application/json; charset=utf-8".toMediaType())
                }
                else -> null
            }

            val builder = Request.Builder().url(fullUrl)
            when (request.method) {
                HttpMethod.GET -> builder.get()
                HttpMethod.POST -> builder.post(body!!)
                HttpMethod.PUT -> builder.put(body!!)
                HttpMethod.DELETE -> if (body != null) builder.delete(body) else builder.delete()
            }

            client.newCall(builder.build()).execute().use { resp ->
                val bytes = resp.body?.bytes() ?: ByteArray(0)
                NetLogger.debug("OkHttpNetworkClient", "Ответ сервера", "code=${resp.code}, bytes=${bytes.size}")
                NetworkResult.Success(HttpResponse(resp.code, bytes))
            }
        } catch (ex: Exception) {
            val mapped = ErrorHandler.mapException(ex)
            NetLogger.error("OkHttpNetworkClient", "Сбой запроса", "${mapped.message} ($fullUrl)", ex)
            NetworkResult.Error(mapped)
        }
    }
}
