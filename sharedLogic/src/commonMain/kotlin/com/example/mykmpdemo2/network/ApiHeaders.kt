package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.PlatformRequestHeaders

/**
 * 公共请求头生成与 Header 名称常量。
 *
 * 对应参考工程 AppContext.setHeader()，统一注入 Content-Type、UUID、Platform、
 * Accept-Language、Device-Brand、Device-Model；Authorization 由 token 层单独注入。
 * 名称常量也集中在此，避免散落在 ApiConfig 或各调用方。
 */
object ApiHeaders {
    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_CONTENT_TYPE = "Content-Type"
    const val HEADER_UUID = "UUID"
    const val HEADER_PLATFORM = "Platform"
    const val HEADER_ACCEPT_LANGUAGE = "Accept-Language"
    const val HEADER_DEVICE_BRAND = "Device-Brand"
    const val HEADER_DEVICE_MODEL = "Device-Model"
    const val HEADER_TOKEN_RETRY = "x-token-retry"
    const val VALUE_CONTENT_TYPE_JSON = "application/json;charset=UTF-8"

    fun commonHeaders(
        platform: PlatformRequestHeaders,
        contentType: String? = VALUE_CONTENT_TYPE_JSON,
    ): Map<String, String> = buildMap {
        if (contentType != null) put(HEADER_CONTENT_TYPE, contentType)
        put(HEADER_UUID, platform.uuid)
        put(HEADER_PLATFORM, platform.platform)
        put(HEADER_ACCEPT_LANGUAGE, platform.acceptLanguage)
        put(HEADER_DEVICE_BRAND, platform.deviceBrand)
        put(HEADER_DEVICE_MODEL, platform.deviceModel)
    }
}
