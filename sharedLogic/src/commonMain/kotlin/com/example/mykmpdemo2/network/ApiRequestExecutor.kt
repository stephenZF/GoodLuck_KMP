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
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/**
 * 受保护接口统一执行器。
 *
 * 流程：注入公共 Header 与 Authorization -> 记录请求日志 -> 单次读取响应体并记录日志 ->
 * 识别业务码；服务端返回 token 失效时清缓存、强制刷新并只重放一次。
 * 响应体每次请求只读取一次，避免 token 判断与业务解码竞争同一个 Ktor 响应流。
 */
class ApiRequestExecutor(
    private val client: HttpClient,
    private val tokenManager: TokenManager,
    private val platformHeaders: () -> PlatformRequestHeaders = { platformRequestHeaders },
    private val monotonicClock: () -> Long = { monotonicMillis() },
) {
    suspend fun <T> execute(
        path: String,
        method: HttpMethod = HttpMethod.Get,
        parameters: Map<String, Any?> = emptyMap(),
        body: Any? = null,
        contentType: String? = ApiHeaders.VALUE_CONTENT_TYPE_JSON,
        extraHeaders: Map<String, String> = emptyMap(),
        authenticated: Boolean = true,
        logBody: String? = null,
        decoder: (String) -> T,
    ): T {
        var tokenRetry = 0
        var tokenHeader = if (authenticated) safeTokenHeader() else ""

        while (true) {
            val headers = buildMap {
                putAll(ApiHeaders.commonHeaders(platformHeaders(), contentType))
                putAll(extraHeaders)
                if (authenticated) {
                    put(ApiHeaders.HEADER_AUTHORIZATION, tokenHeader)
                    if (tokenRetry > 0) put(ApiHeaders.HEADER_TOKEN_RETRY, tokenRetry.toString())
                }
            }
            val started = monotonicClock()
            ApiLogger.request(
                method = method.value,
                path = path,
                parameters = parameters,
                authorization = if (authenticated) tokenHeader else null,
                body = logBody ?: body as? String,
            )

            val response = try {
                client.request(path) {
                    this.method = method
                    headers.forEach { (name, value) -> header(name, value) }
                    parameters.forEach { (key, value) ->
                        if (value != null) parameter(key, value)
                    }
                    if (body != null) setBody(body)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                throw mapRequestError(error, path, method, started)
            }

            val status = response.status.value
            val rawBody = try {
                response.bodyAsText()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val apiError = ApiException(
                    ApiErrorCode.PARSE_ERROR,
                    "读取响应失败：${error.message ?: "未知错误"}",
                    cause = error,
                )
                ApiLogger.error("读取响应", apiError.code, error, apiError.message)
                throw apiError
            }

            ApiLogger.response(method.value, path, status, started, rawBody)

            if (status !in 200..299) {
                val code = ApiErrorCode.fromHttp(status)
                val apiError = ApiException(code, "HTTP 状态异常：$status", serverCode = status)
                ApiLogger.error("HTTP 状态", code, null, "status=$status body=$rawBody")
                throw apiError
            }

            val envelope = readEnvelope(rawBody)
            if (authenticated && envelope.code == ApiConfig.CODE_INVALID_TOKEN) {
                if (tokenRetry >= ApiConfig.MAX_TOKEN_RETRY) {
                    val apiError = ApiException(
                        ApiErrorCode.TOKEN_INVALID,
                        "token 刷新后仍然失效",
                        serverCode = envelope.code,
                    )
                    ApiLogger.error("token 重放", apiError.code, null, apiError.message)
                    throw apiError
                }
                ApiLogger.event("服务端返回 token 失效，清除缓存并刷新后重放一次")
                tokenManager.invalidate()
                tokenHeader = safeTokenHeader(forceRefresh = true)
                tokenRetry++
                continue
            }

            if (envelope.code != null && envelope.code != ApiConfig.CODE_SUCCESS) {
                val code = ApiErrorCode.fromBusiness(envelope.code)
                val apiError = ApiException(
                    code,
                    "业务错误 code=${envelope.code} msg=${envelope.msg.orEmpty()}",
                    serverCode = envelope.code,
                )
                ApiLogger.error("业务状态", code, null, apiError.message)
                throw apiError
            }

            return try {
                decoder(rawBody)
            } catch (error: ApiException) {
                throw error
            } catch (error: Exception) {
                val apiError = ApiException(
                    ApiErrorCode.PARSE_ERROR,
                    "解析响应失败：${error.message ?: "数据格式异常"}",
                    cause = error,
                )
                ApiLogger.error("解析响应", apiError.code, error, apiError.message)
                throw apiError
            }
        }
    }

    private suspend fun safeTokenHeader(forceRefresh: Boolean = false): String = try {
        tokenManager.authorizationHeader(forceRefresh)
    } catch (error: ApiException) {
        ApiLogger.error("获取 token", error.code, error, error.message)
        throw error
    }

    /** 把传输层异常统一映射为错误码；响应体仅在 debug 下作为完整日志输出。 */
    private suspend fun mapRequestError(
        error: Exception,
        path: String,
        method: HttpMethod,
        startMillis: Long,
    ): ApiException {
        val apiError = when (error) {
            is ApiException -> error
            is HttpRequestTimeoutException, is ConnectTimeoutException -> ApiException(
                ApiErrorCode.TIMEOUT,
                "请求超时",
                cause = error,
            )
            is ClientRequestException -> ApiException(
                ApiErrorCode.HTTP_CLIENT,
                "HTTP ${error.response.status.value}",
                serverCode = error.response.status.value,
                cause = error,
            )
            is ServerResponseException -> ApiException(
                ApiErrorCode.HTTP_SERVER,
                "HTTP ${error.response.status.value}",
                serverCode = error.response.status.value,
                cause = error,
            )
            is ResponseException -> ApiException(
                ApiErrorCode.HTTP_ERROR,
                "HTTP ${error.response.status.value}",
                serverCode = error.response.status.value,
                cause = error,
            )
            else -> ApiException(ApiErrorCode.NO_NETWORK, "网络连接失败", cause = error)
        }

        if (error is ResponseException) {
            val body = try {
                error.response.bodyAsText()
            } catch (_: Exception) {
                ""
            }
            ApiLogger.response(method.value, path, error.response.status.value, startMillis, body, true)
        }
        ApiLogger.error("发送请求", apiError.code, error, apiError.message)
        return apiError
    }

    /** 解析响应信封中的业务码和原始提示；原始提示只进入调试日志。 */
    private fun readEnvelope(rawBody: String): EnvelopeInfo {
        val obj = apiJson.parseToJsonElement(rawBody) as? JsonObject ?: return EnvelopeInfo(null, null)
        val primitive = obj["code"] as? JsonPrimitive
        val code = primitive?.intOrNull ?: primitive?.content?.trim()?.toIntOrNull()
        val msg = (obj["msg"] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() }
            ?: (obj["message"] as? JsonPrimitive)?.content
        return EnvelopeInfo(code, msg)
    }

    private data class EnvelopeInfo(val code: Int?, val msg: String?)
}
