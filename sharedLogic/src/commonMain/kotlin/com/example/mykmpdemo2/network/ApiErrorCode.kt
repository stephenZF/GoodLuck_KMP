package com.example.mykmpdemo2.network

/**
 * 全局统一错误码。
 *
 * 共享层只负责识别并透出稳定错误码，不持有任何可直接展示的多语言文案；
 * Android/iOS 各自按错误码映射到本地化资源，避免把服务端原始报错或异常文本暴露给用户。
 */
enum class ApiErrorCode(val value: Int) {
    SUCCESS(0),

    /** 服务端明确返回的 token 失效。 */
    TOKEN_INVALID(100200),

    /** 共享层本地判定：刷新 token 失败。 */
    TOKEN_REFRESH_FAILED(9_001),

    /** 以下错误码沿用参考工程 ReturnStatus 中的业务码。 */
    NO_PERMISSION(10002),
    LOGIN_INVALID(10003),
    IP_FORBIDDEN(10004),
    RATE_LIMITED(10005),
    MISSING_PARAMETER(10006),
    ACCOUNT_DISABLED(10007),
    NO_NETWORK(10101),
    TIMEOUT(10104),

    /** 以下为共享层本地错误码，避开服务端业务码区间。 */
    HTTP_CLIENT(9_002),
    HTTP_SERVER(9_003),
    HTTP_ERROR(9_004),
    PARSE_ERROR(9_005),
    BUSINESS_ERROR(9_006),
    UNKNOWN(999_999);

    companion object {
        /** 把服务端业务码映射为统一错误码；未知业务码统一收敛为 BUSINESS_ERROR。 */
        fun fromBusiness(code: Int?): ApiErrorCode = when (code) {
            SUCCESS.value -> SUCCESS
            TOKEN_INVALID.value -> TOKEN_INVALID
            NO_PERMISSION.value -> NO_PERMISSION
            LOGIN_INVALID.value -> LOGIN_INVALID
            IP_FORBIDDEN.value -> IP_FORBIDDEN
            RATE_LIMITED.value -> RATE_LIMITED
            MISSING_PARAMETER.value -> MISSING_PARAMETER
            ACCOUNT_DISABLED.value -> ACCOUNT_DISABLED
            NO_NETWORK.value -> NO_NETWORK
            TIMEOUT.value -> TIMEOUT
            else -> BUSINESS_ERROR
        }

        /** 把 HTTP 状态码映射为统一错误码。 */
        fun fromHttp(status: Int): ApiErrorCode = when (status) {
            in 400..499 -> HTTP_CLIENT
            in 500..599 -> HTTP_SERVER
            else -> HTTP_ERROR
        }
    }
}
