package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.PlatformRequestHeaders

/**
 * 公共请求头生成。
 *
 * 对应参考工程 AppContext.setHeader()，统一注入 Content-Type、UUID、Platform、
 * Accept-Language、Device-Brand、Device-Model；Authorization 由 token 层单独注入。
 */
object ApiHeaders {
    fun commonHeaders(
        platform: PlatformRequestHeaders,
        contentType: String? = ApiConfig.VALUE_CONTENT_TYPE_JSON,
    ): Map<String, String> = buildMap {
        if (contentType != null) put(ApiConfig.HEADER_CONTENT_TYPE, contentType)
        put(ApiConfig.HEADER_UUID, platform.uuid)
        put(ApiConfig.HEADER_PLATFORM, platform.platform)
        put(ApiConfig.HEADER_ACCEPT_LANGUAGE, platform.acceptLanguage)
        put(ApiConfig.HEADER_DEVICE_BRAND, platform.deviceBrand)
        put(ApiConfig.HEADER_DEVICE_MODEL, platform.deviceModel)
    }
}
