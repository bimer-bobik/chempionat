package com.fnch.netlib

import com.fnch.netlib.clients.ApplicantClient
import com.fnch.netlib.clients.AuthClient
import com.fnch.netlib.clients.CandidateCardClient
import com.fnch.netlib.clients.HiringDictionaryClient
import com.fnch.netlib.clients.IApplicantClient
import com.fnch.netlib.clients.IAuthClient
import com.fnch.netlib.clients.ICandidateCardClient
import com.fnch.netlib.clients.IHiringDictionaryClient
import com.fnch.netlib.clients.IVacancyClient
import com.fnch.netlib.clients.VacancyClient
import com.fnch.netlib.core.IHttpClient
import com.fnch.netlib.core.ITokenProvider
import com.fnch.netlib.core.InMemoryTokenProvider
import com.fnch.netlib.core.NetworkConfig
import com.fnch.netlib.core.OkHttpNetworkClient

/**
 * Описание назначения класса: Фабрика-фасад NetLib, предоставляющая изолированные интерфейсы клиентов по принципу ISP.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibClientFactory(
    config: NetworkConfig,
    val tokenProvider: ITokenProvider = InMemoryTokenProvider(),
    private val httpClient: IHttpClient = OkHttpNetworkClient(config, tokenProvider),
) {
    val authClient: IAuthClient by lazy { AuthClient(httpClient, tokenProvider) }
    val vacancyClient: IVacancyClient by lazy { VacancyClient(httpClient) }
    val applicantClient: IApplicantClient by lazy { ApplicantClient(httpClient) }
    val dictionaryClient: IHiringDictionaryClient by lazy { HiringDictionaryClient(httpClient) }
    val candidateCardClient: ICandidateCardClient by lazy { CandidateCardClient(httpClient) }
}
