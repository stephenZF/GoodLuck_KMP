package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.PlatformRequestHeaders
import com.example.mykmpdemo2.platform.monotonicMillis
import com.example.mykmpdemo2.platform.platformRequestHeaders
import io.ktor.client.HttpClient
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/** token 接口响应信封：{"code":0,"msg":"","data":{...}}。 */
@Serializable
data class TokenEnvelope(
    val code: Int? = null,
    val msg: String? = null,
    val data: TokenInfo? = null,
)

/** token 远程数据源抽象，便于单测注入假实现。 */
interface TokenRemoteDataSource {
    suspend fun getToken(): TokenInfo
    suspend fun refreshToken(): TokenInfo
}

/**
 * 从 prs/api/v1/token 获取 token。
 *
 * 参考工程首次使用 POST、刷新使用 PUT，凭据为 Authorization: Basic(base64(clientId:md5(secret)))；
 * 同时补齐 AppContext 中定义的公共 Header，保证与获取 token 时一致。
 */
class KtorTokenRemoteDataSource(
    private val client: HttpClient,
    private val platformHeaders: () -> PlatformRequestHeaders = { platformRequestHeaders },
) : TokenRemoteDataSource {

    override suspend fun getToken(): TokenInfo = request(HttpMethod.Post)

    override suspend fun refreshToken(): TokenInfo = request(HttpMethod.Put)

    private suspend fun request(method: HttpMethod): TokenInfo {
        val path = ApiEndpoints.Token.PATH
        val authorization = basicAuthorization()
        val commonHeaders = ApiHeaders.commonHeaders(
            platformHeaders(),
            ApiHeaders.VALUE_CONTENT_TYPE_JSON,
        )
        val started = monotonicMillis()
        ApiLogger.request(method.value, path, authorization = authorization, body = "{}")

        val response = try {
            when (method) {
                HttpMethod.Post -> client.post(path) {
                    commonHeaders.forEach { (name, value) -> header(name, value) }
                    header(ApiHeaders.HEADER_AUTHORIZATION, authorization)
                    contentType(ContentType.Application.Json)
                    setBody("{}")
                }
                else -> client.put(path) {
                    commonHeaders.forEach { (name, value) -> header(name, value) }
                    header(ApiHeaders.HEADER_AUTHORIZATION, authorization)
                    contentType(ContentType.Application.Json)
                    setBody("{}")
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw mapTokenError(error, method, path, started)
        }

        val rawBody = try {
            response.bodyAsText()
        } catch (error: Exception) {
            val apiError = TokenRefreshException("读取 token 响应失败", error)
            ApiLogger.error("读取 token 响应", apiError.code, error, apiError.message)
            throw apiError
        }

        ApiLogger.response(method.value, path, response.status.value, started, rawBody, true)

        if (response.status.value !in 200..299) {
            val apiError = TokenRefreshException(
                "token 接口 HTTP ${response.status.value}",
                serverCode = response.status.value,
            )
            ApiLogger.error("token HTTP 状态", apiError.code, null, apiError.message)
            throw apiError
        }

        val envelope = try {
            apiJson.decodeFromString<TokenEnvelope>(rawBody)
        } catch (error: Exception) {
            val apiError = TokenRefreshException("解析 token 响应失败", error)
            ApiLogger.error("解析 token 响应", apiError.code, error, apiError.message)
            throw apiError
        }

        if (envelope.code != null && envelope.code != ApiConfig.CODE_SUCCESS) {
            val apiError = TokenRefreshException(
                "token 业务错误 code=${envelope.code} msg=${envelope.msg.orEmpty()}",
                serverCode = envelope.code,
            )
            ApiLogger.error("token 业务状态", apiError.code, null, apiError.message)
            throw apiError
        }

        val token = envelope.data
            ?: throw TokenRefreshException("token 响应数据为空").also {
                ApiLogger.error("token 数据为空", it.code, null, it.message)
            }
        if (token.token.isNullOrBlank()) {
            throw TokenRefreshException("token 值为空").also {
                ApiLogger.error("token 值为空", it.code, null, it.message)
            }
        }
        return token
    }

    private suspend fun mapTokenError(
        error: Exception,
        method: HttpMethod,
        path: String,
        startMillis: Long,
    ): ApiException {
        val apiError = when (error) {
            is ApiException -> error
            is HttpRequestTimeoutException, is ConnectTimeoutException ->
                TokenRefreshException("token 请求超时", error)
            is ClientRequestException -> TokenRefreshException(
                "token 认证失败 HTTP ${error.response.status.value}",
                error,
                error.response.status.value,
            )
            is ServerResponseException -> TokenRefreshException(
                "token 服务异常 HTTP ${error.response.status.value}",
                error,
                error.response.status.value,
            )
            is ResponseException -> TokenRefreshException(
                "token 请求失败 HTTP ${error.response.status.value}",
                error,
                error.response.status.value,
            )
            else -> TokenRefreshException("token 网络连接失败", error)
        }
        if (error is ResponseException) {
            val body = try {
                error.response.bodyAsText()
            } catch (_: Exception) {
                ""
            }
            ApiLogger.response(method.value, path, error.response.status.value, startMillis, body, true)
        }
        ApiLogger.error("发送 token 请求", apiError.code, error, apiError.message)
        return apiError
    }

    companion object {
        @OptIn(ExperimentalEncodingApi::class)
        fun basicAuthorization(): String {
            val secret = Md5.hex(ApiConfig.CLIENT_SECRET)
            val raw = "${ApiConfig.CLIENT_ID}:$secret".encodeToByteArray()
            return "${ApiConfig.BASIC_PREFIX}${Base64.Default.encode(raw)}"
        }
    }
}
