package com.example.mykmpdemo2.network

/**
 * 共享数据层统一异常。
 *
 * [message] 只用于日志排查，禁止直接作为 UI 文案展示；
 * UI 必须读取 [code] 并由各端映射到本地化字符串资源。
 */
open class ApiException(
    val code: ApiErrorCode,
    debugMessage: String,
    val serverCode: Int? = null,
    cause: Throwable? = null,
) : RuntimeException(debugMessage, cause)

/** token 获取或刷新失败；调用方不应无限重试。 */
class TokenRefreshException(
    debugMessage: String,
    cause: Throwable? = null,
    serverCode: Int? = null,
) : ApiException(ApiErrorCode.TOKEN_REFRESH_FAILED, debugMessage, serverCode, cause)
