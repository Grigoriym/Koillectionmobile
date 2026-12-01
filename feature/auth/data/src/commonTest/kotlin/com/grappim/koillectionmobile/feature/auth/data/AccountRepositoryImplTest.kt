package com.grappim.koillectionmobile.feature.auth.data

import com.grappim.kit.testing.FakeCustomHeadersStorage
import com.grappim.koillectionmobile.core.api.BaseUrlProvider
import com.grappim.koillectionmobile.core.api.configureKoillectionClient
import com.grappim.koillectionmobile.core.domain.KoillectionError
import com.grappim.koillectionmobile.core.storage.Credentials
import com.grappim.koillectionmobile.core.testing.FakeSessionStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AccountRepositoryImplTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun repository(serverUrl: String, body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        AccountRepositoryImpl(
            HttpClient(
                MockEngine { request ->
                    requests += request
                    respond(body, status, headersOf(HttpHeaders.ContentType, "application/ld+json"))
                }
            ) {
                val session = FakeSessionStorage(
                    serverUrl = serverUrl,
                    credentials = Credentials(username = "tester", password = "hunter2"),
                    token = "jwt"
                )
                configureKoillectionClient(
                    json = Json { ignoreUnknownKeys = true },
                    baseUrlProvider = object : BaseUrlProvider {
                        override fun getBaseUrl(): String = session.serverUrl
                    },
                    sessionStorage = session,
                    customHeadersStorage = FakeCustomHeadersStorage(),
                    logLevel = LogLevel.NONE
                )
            }
        )

    @Test
    fun `getDateFormat reads the date format of the one user in the list`() = runTest {
        val result = repository("https://koi.example/sub", USERS_PAGE).getDateFormat()

        assertEquals("d/m/Y", result.getOrThrow())
        assertEquals("/sub/api/users", requests.single().url.encodedPath)
    }

    @Test
    fun `getDateFormat at a root-path server reads api users`() = runTest {
        repository("https://koi.example", USERS_PAGE).getDateFormat()

        assertEquals("/api/users", requests.single().url.encodedPath)
    }

    @Test
    fun `a failed read is a KoillectionError`() = runTest {
        val result = repository("https://koi.example", "", HttpStatusCode.InternalServerError).getDateFormat()

        assertIs<KoillectionError>(result.exceptionOrNull())
    }

    private companion object {
        /** `GET /api/users` from the local test instance (M14.27), cut to the keys around `dateFormat`. */
        const val USERS_PAGE = """{"@context":"/api/contexts/User","@id":"/api/users","@type":"Collection",""" +
            """"totalItems":1,"member":[{"@id":"/api/users/u1","@type":"User","id":"u1",""" +
            """"username":"tester","locale":"en","timezone":"Europe/Berlin","dateFormat":"d/m/Y"}]}"""
    }
}
