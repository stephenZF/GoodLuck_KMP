package com.example.mykmpdemo2.network

/**
 * 接口地址集中管理。
 *
 * 仅从参考工程的 Retrofit 声明中提取相对路径，不引入 Retrofit/RxJava 依赖。
 * 服务地址由宿主环境注入，各端用 createHttpClient(baseUrl) 设置；本文件不持有绝对地址。
 * 业务码、重试策略和 token 凭据见 [ApiConfig]；请求头名称见 [ApiHeaders]。
 */
object ApiEndpoints {
    /** token 首次获取与刷新。 */
    object Token {
        const val PATH = "prs/api/v1/token"
    }

    /** 国家/国际区号列表。 */
    object CountryCode {
        const val PATH = "prs/api/v1/user/country-codes"
    }

    /** 用户附件多图上传。 */
    object Attachment {
        const val PATH = "mnc/api/v1/user/attachments"
    }

    /** 球员身价排行榜。 */
    object PlayerValue {
        const val PATH = "rns/api/v1/match/rank/player/market-value"
    }

    /** 无需鉴权的 JSON POST 回显地址，用于验证通用请求层。 */
    object Test {
        const val JSON_POST_URL = "https://httpbin.org/post"
    }
}
