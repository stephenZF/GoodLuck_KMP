package com.example.mykmpdemo2.network

/**
 * 协议级常量：业务码、重试策略、token 时效与凭据。
 *
 * 接口地址见 [ApiEndpoints]，请求头名称见 [ApiHeaders]。
 */
object ApiConfig {
    const val BEARER_PREFIX = "Bearer "
    const val BASIC_PREFIX = "Basic "

    /** token 接口使用 Basic 凭据：clientId:md5(clientSecret)。 */
    const val CLIENT_ID = "kaiyun001"
    const val CLIENT_SECRET = "kaiyun001001"

    /** 提前 5 分钟刷新，避免请求过程中 token 过期。 */
    const val REFRESH_SKEW_SECONDS = 300L

    /** 服务端既未返回 expires_at 也未返回有效 expires_in 时的兜底有效期。 */
    const val FALLBACK_EXPIRES_IN_SECONDS = 600L

    /** 服务端响应信封中代表成功和 token 失效的业务码。 */
    const val CODE_SUCCESS = 0
    const val CODE_INVALID_TOKEN = 100200

    /** token 失效最多重放一次，避免死循环。 */
    const val MAX_TOKEN_RETRY = 1
}
