package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.PlatformRequestHeaders
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 公共 Header 生成测试。 */
class ApiHeadersTest {

    private val platform = PlatformRequestHeaders(
        platform = "Android",
        uuid = "uuid-123",
        acceptLanguage = "zh",
        deviceBrand = "Google",
        deviceModel = "Pixel",
    )

    @Test
    fun commonHeadersMatchAppContextContract() {
        val headers = ApiHeaders.commonHeaders(platform)

        assertEquals(ApiConfig.VALUE_CONTENT_TYPE_JSON, headers[ApiConfig.HEADER_CONTENT_TYPE])
        assertEquals("uuid-123", headers[ApiConfig.HEADER_UUID])
        assertEquals("Android", headers[ApiConfig.HEADER_PLATFORM])
        assertEquals("zh", headers[ApiConfig.HEADER_ACCEPT_LANGUAGE])
        assertEquals("Google", headers[ApiConfig.HEADER_DEVICE_BRAND])
        assertEquals("Pixel", headers[ApiConfig.HEADER_DEVICE_MODEL])
        assertEquals(6, headers.size)
    }

    @Test
    fun multipartDoesNotOverrideContentType() {
        val headers = ApiHeaders.commonHeaders(platform, contentType = null)

        assertNull(headers[ApiConfig.HEADER_CONTENT_TYPE])
        assertEquals("uuid-123", headers[ApiConfig.HEADER_UUID])
    }
}
