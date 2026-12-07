package com.example.mykmpdemo2.network

/**
 * 接口契约常量，仅从参考工程的 Retrofit 声明中提取路径、参数名和鉴权约定，
 * 不引入 Retrofit/RxJava 依赖。
 */
object ApiConfig {
    const val BASE_URL = "https://api.test.kysports.work/"

    /** 首次获取 token。 */
    const val TOKEN_PATH = "prs/api/v1/token"

    /** 国家/国际区号列表。 */
    const val COUNTRY_CODES_PATH = "prs/api/v1/user/country-codes"

    /** 用户附件多图上传。 */
    const val USER_ATTACHMENTS_PATH = "mnc/api/v1/user/attachments"

    /** 球员身价排行榜。 */
    const val PLAYER_VALUE_RANK_PATH = "rns/api/v1/match/rank/player/market-value"

    /** 无需鉴权的 JSON POST 回显地址，用于验证通用请求层。 */
    const val TEST_JSON_POST_URL = "https://httpbin.org/post"

    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_CONTENT_TYPE = "Content-Type"
    const val HEADER_UUID = "UUID"
    const val HEADER_PLATFORM = "Platform"
    const val HEADER_ACCEPT_LANGUAGE = "Accept-Language"
    const val HEADER_DEVICE_BRAND = "Device-Brand"
    const val HEADER_DEVICE_MODEL = "Device-Model"

    const val VALUE_CONTENT_TYPE_JSON = "application/json;charset=UTF-8"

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
    const val HEADER_TOKEN_RETRY = "x-token-retry"
}
