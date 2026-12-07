package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.PlatformRequestHeaders
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** 请求执行器 Header 注入测试。 */
class ApiRequestExecutorTest {

    private val platformHeaders = PlatformRequestHeaders(
        platform = "Android",
        uuid = "uuid-123",
        acceptLanguage = "zh",
        deviceBrand = "Google",
        deviceModel = "Pixel",
    )

    private fun executor(client: HttpClient): ApiRequestExecutor {
        val store = InMemoryTokenStore().apply {
            save(TokenInfo(token = "abc123", expires_at = 9_999_999_999L))
        }
        val remote = object : TokenRemoteDataSource {
            override suspend fun getToken(): TokenInfo = error("测试不应请求 token")
            override suspend fun refreshToken(): TokenInfo = error("测试不应刷新 token")
        }
        val tokenManager = TokenManager(store, remote, clock = { 1000 })
        return ApiRequestExecutor(
            client = client,
            tokenManager = tokenManager,
            platformHeaders = { platformHeaders },
            monotonicClock = { 0L },
        )
    }

    @Test
    fun protectedRequestInjectsAllHeaders() = runTest {
        var captured: HttpRequestData? = null
        val client = HttpClient(MockEngine { request ->
            captured = request
            respond("""{"code":0,"msg":"","data":{}}""", HttpStatusCode.OK)
        })

        val body = executor(client).execute("test") { it }

        assertEquals("""{"code":0,"msg":"","data":{}}""", body)
        val headers = requireNotNull(captured).headers
        assertEquals("Bearer abc123", headers[ApiConfig.HEADER_AUTHORIZATION])
        assertEquals(ApiConfig.VALUE_CONTENT_TYPE_JSON, headers[ApiConfig.HEADER_CONTENT_TYPE])
        assertEquals("uuid-123", headers[ApiConfig.HEADER_UUID])
        assertEquals("Android", headers[ApiConfig.HEADER_PLATFORM])
        assertEquals("zh", headers[ApiConfig.HEADER_ACCEPT_LANGUAGE])
        assertEquals("Google", headers[ApiConfig.HEADER_DEVICE_BRAND])
        assertEquals("Pixel", headers[ApiConfig.HEADER_DEVICE_MODEL])
        assertNull(headers[ApiConfig.HEADER_TOKEN_RETRY])
    }

    @Test
    fun unauthenticatedRequestKeepsCommonHeadersWithoutToken() = runTest {
        var captured: HttpRequestData? = null
        val client = HttpClient(MockEngine { request ->
            captured = request
            respond("""{"ok":true}""", HttpStatusCode.OK)
        })

        executor(client).execute(
            path = "https://example.invalid/post",
            method = HttpMethod.Post,
            body = "{}",
            authenticated = false,
        ) { it }

        val headers = requireNotNull(captured).headers
        assertNull(headers[ApiConfig.HEADER_AUTHORIZATION])
        assertNotNull(headers[ApiConfig.HEADER_UUID])
    }
}
