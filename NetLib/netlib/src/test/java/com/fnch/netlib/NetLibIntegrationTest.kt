package com.fnch.netlib

import com.fnch.netlib.core.MultipartFilePart
import com.fnch.netlib.core.NetworkConfig
import com.fnch.netlib.core.NetworkError
import com.fnch.netlib.core.NetworkResult
import com.fnch.netlib.models.ApplicantListFilterDto
import com.fnch.netlib.models.AuthRequestDto
import com.fnch.netlib.models.CommentDto
import com.fnch.netlib.models.RegisterRequestDto
import com.fnch.netlib.models.RemoveCardDto
import com.fnch.netlib.models.UpdateHrDto
import com.fnch.netlib.models.UpdateStatusDto
import com.fnch.netlib.models.VacancyDto
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Описание назначения класса: Интеграционные тесты всех 27 эндпоинтов NetLib и обработки сетевых/HTTP ошибок.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
class NetLibIntegrationTest {
    private lateinit var server: MockWebServer
    private lateinit var factory: NetLibClientFactory

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val config = NetworkConfig(baseUrl = server.url("/").toString())
        factory = NetLibClientFactory(config)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `auth endpoints login register profile logout work and manage token`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"token":"jwt-123","user":{"id":"1","email":"hr@co.ru"}}"""))
        val loginRes = factory.authClient.login(AuthRequestDto("hr@co.ru", "pass1234"))
        assertTrue(loginRes is NetworkResult.Success)
        assertEquals("jwt-123", factory.tokenProvider.getToken())
        assertEquals("POST /auth", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"token":"jwt-reg"}"""))
        val regRes = factory.authClient.register(RegisterRequestDto("Ivan", "Petrov", "ivan@co.ru", "12345678", "12345678"))
        assertTrue(regRes is NetworkResult.Success)
        assertEquals("POST /register", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"1","email":"hr@co.ru","role":"Recruiter"}"""))
        val profRes = factory.authClient.getProfileByToken()
        assertTrue(profRes is NetworkResult.Success)
        val profReq = server.takeRequest()
        assertEquals("GET /auth/profileByToken", profReq.requestLine.substringBefore(" HTTP/"))
        assertEquals("Bearer jwt-123", profReq.getHeader("Authorization"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(""))
        val logoutRes = factory.authClient.logout()
        assertTrue(logoutRes is NetworkResult.Success)
        assertNull(factory.tokenProvider.getToken())
        assertEquals("GET /logout", server.takeRequest().requestLine.substringBefore(" HTTP/"))
    }

    @Test
    fun `vacancy endpoints CRUD upload and short list work`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":"v1","title":"Android Dev"}]"""))
        assertTrue(factory.vacancyClient.getVacancies(1, 50, "Android") is NetworkResult.Success)
        assertTrue(server.takeRequest().path!!.startsWith("/vacancy"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"v2","title":"QA"}"""))
        assertTrue(factory.vacancyClient.createVacancy(VacancyDto(title = "QA")) is NetworkResult.Success)
        assertEquals("POST /vacancy", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"v2","title":"QA"}"""))
        assertTrue(factory.vacancyClient.getVacancyById("v2") is NetworkResult.Success)
        assertEquals("GET /vacancy/v2", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"v2","title":"QA Lead"}"""))
        assertTrue(factory.vacancyClient.updateVacancy("v2", VacancyDto(id = "v2", title = "QA Lead")) is NetworkResult.Success)
        assertEquals("PUT /vacancy/v2", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(""))
        assertTrue(factory.vacancyClient.deleteVacancy("v2") is NetworkResult.Success)
        assertEquals("DELETE /vacancy/v2", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":"f1","name":"spec.pdf","sizeBytes":4}]"""))
        val uploadRes = factory.vacancyClient.uploadVacancyFiles(
            "v2",
            listOf(MultipartFilePart("files", "spec.pdf", "application/pdf", byteArrayOf(1, 2, 3, 4))),
        )
        assertTrue(uploadRes is NetworkResult.Success)
        assertEquals("POST /vacancy/v2/upload-files", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":"v1","name":"Android Dev"}]"""))
        assertTrue(factory.vacancyClient.getShortVacancies() is NetworkResult.Success)
        assertEquals("GET /vacancy/short", server.takeRequest().requestLine.substringBefore(" HTTP/"))
    }

    @Test
    fun `applicant employee and dictionary endpoints work`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":"a1","fullName":"Alex"}]"""))
        assertTrue(factory.applicantClient.getApplicantList(ApplicantListFilterDto()) is NetworkResult.Success)
        assertEquals("POST /employee/applicantListBy", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":"e1","fullName":"Sarah","email":"s@co.ru"}"""))
        assertTrue(factory.applicantClient.getEmployeeById("e1") is NetworkResult.Success)
        assertEquals("GET /employee/e1", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":"e1","name":"Sarah"}]"""))
        assertTrue(factory.applicantClient.getShortStaff() is NetworkResult.Success)
        assertEquals("GET /employee/shortStaff", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("PNG_BYTES"))
        val avatar = factory.applicantClient.getUserAvatar("e1")
        assertTrue(avatar is NetworkResult.Success)
        assertArrayEquals("PNG_BYTES".toByteArray(), avatar.getOrNull())
        assertEquals("GET /userAvatar?id=e1", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        val dictPaths = listOf(
            "/hiring/departments" to { factory.dictionaryClient.getDepartments() },
            "/hiring/positions" to { factory.dictionaryClient.getPositions() },
            "/hiring/vacancies" to { factory.dictionaryClient.getHiringVacancies() },
            "/dictionary/city" to { factory.dictionaryClient.getCities() },
            "/dictionary/status" to { factory.dictionaryClient.getStatuses() },
            "/dictionary/candidateStatuses" to { factory.dictionaryClient.getCandidateStatuses() },
        )
        dictPaths.forEach { (expectedPath, call) ->
            server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
            assertTrue(call() is NetworkResult.Success)
            assertEquals("GET $expectedPath", server.takeRequest().requestLine.substringBefore(" HTTP/"))
        }
    }

    @Test
    fun `candidate board endpoints work`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"cardId":"c1","fullName":"Elena","vacancyTitle":"UX"}]"""))
        assertTrue(factory.candidateCardClient.getBoardCandidates() is NetworkResult.Success)
        assertTrue(server.takeRequest().path!!.startsWith("/candidates/vacancies"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"comment":"Strong portfolio"}"""))
        assertTrue(factory.candidateCardClient.getCardComment("c1") is NetworkResult.Success)
        assertEquals("GET /candidates/card/comment/c1", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(""))
        assertTrue(factory.candidateCardClient.updateCardComment("c1", CommentDto("Updated")) is NetworkResult.Success)
        assertEquals("PUT /candidates/card/comment/c1", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(""))
        assertTrue(factory.candidateCardClient.updateCardHr("c1", UpdateHrDto("e1")) is NetworkResult.Success)
        assertEquals("PUT /candidates/card/hr/c1", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(""))
        assertTrue(factory.candidateCardClient.updateCandidateStatus(UpdateStatusDto("a1", "s1")) is NetworkResult.Success)
        assertEquals("PUT /candidates/status", server.takeRequest().requestLine.substringBefore(" HTTP/"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(""))
        assertTrue(factory.candidateCardClient.removeCardFromBoard("c1", RemoveCardDto("s2")) is NetworkResult.Success)
        assertEquals("PUT /candidates/card/c1", server.takeRequest().requestLine.substringBefore(" HTTP/"))
    }

    @Test
    fun `server errors and no internet return typed NetworkError`() {
        server.enqueue(MockResponse().setResponseCode(409).setBody("Email already exists"))
        val conflict = factory.authClient.register(RegisterRequestDto("A", "B", "a@b.ru", "12345678", "12345678"))
        assertTrue(conflict.errorOrNull() is NetworkError.Conflict)

        server.enqueue(MockResponse().setResponseCode(500).setBody("Internal error"))
        val srvErr = factory.vacancyClient.getVacancies()
        assertTrue(srvErr.errorOrNull() is NetworkError.ServerError)

        // Ошибка при отсутствии соединения
        val deadFactory = NetLibClientFactory(NetworkConfig(baseUrl = "http://127.0.0.1:1"))
        val noNet = deadFactory.vacancyClient.getShortVacancies()
        assertTrue(noNet.errorOrNull() is NetworkError.NoInternet)
    }
}
