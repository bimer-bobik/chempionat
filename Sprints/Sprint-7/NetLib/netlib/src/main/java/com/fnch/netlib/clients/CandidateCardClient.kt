package com.fnch.netlib.clients

import com.fnch.netlib.core.HttpMethod
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.core.ResponseParser
import com.fnch.netlib.models.CandidateCardDto
import com.fnch.netlib.models.CommentDto
import com.fnch.netlib.models.RemoveCardDto
import com.fnch.netlib.models.UpdateHrDto
import com.fnch.netlib.models.UpdateStatusDto

/**
 * Описание назначения класса: Интерфейс клиента операций HR-доски и карточек соискателей (ISP).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
interface ICandidateCardClient {
    fun getBoardCandidates(page: Int = 1, pageSize: Int = 50, search: String? = null): NetworkResult<List<CandidateCardDto>>
    fun getCardComment(cardId: String): NetworkResult<CommentDto>
    fun updateCardComment(cardId: String, comment: CommentDto): NetworkResult<Unit>
    fun updateCardHr(cardId: String, hr: UpdateHrDto): NetworkResult<Unit>
    fun updateCandidateStatus(request: UpdateStatusDto): NetworkResult<Unit>
    fun removeCardFromBoard(cardId: String, request: RemoveCardDto): NetworkResult<Unit>
}

/**
 * Описание назначения класса: Реализация ICandidateCardClient для эндпоинтов /candidates/....
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class CandidateCardClient(
    httpClient: IHttpClient,
    parser: ResponseParser = ResponseParser(),
) : BaseNetClient(httpClient, parser), ICandidateCardClient {

    override fun getBoardCandidates(page: Int, pageSize: Int, search: String?): NetworkResult<List<CandidateCardDto>> {
        val params = buildMap {
            put("page", page.toString())
            put("pageSize", pageSize.toString())
            if (!search.isNullOrBlank()) put("search", search)
        }
        return requestList("/candidates/vacancies", HttpMethod.GET, queryParams = params)
    }

    override fun getCardComment(cardId: String): NetworkResult<CommentDto> =
        requestObject("/candidates/card/comment/$cardId", HttpMethod.GET, CommentDto::class.java)

    override fun updateCardComment(cardId: String, comment: CommentDto): NetworkResult<Unit> =
        requestObject("/candidates/card/comment/$cardId", HttpMethod.PUT, Unit::class.java, body = comment)

    override fun updateCardHr(cardId: String, hr: UpdateHrDto): NetworkResult<Unit> =
        requestObject("/candidates/card/hr/$cardId", HttpMethod.PUT, Unit::class.java, body = hr)

    override fun updateCandidateStatus(request: UpdateStatusDto): NetworkResult<Unit> =
        requestObject("/candidates/status", HttpMethod.PUT, Unit::class.java, body = request)

    override fun removeCardFromBoard(cardId: String, request: RemoveCardDto): NetworkResult<Unit> =
        requestObject("/candidates/card/$cardId", HttpMethod.PUT, Unit::class.java, body = request)
}
