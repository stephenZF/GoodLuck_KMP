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

        assertEquals(ApiHeaders.VALUE_CONTENT_TYPE_JSON, headers[ApiHeaders.HEADER_CONTENT_TYPE])
        assertEquals("uuid-123", headers[ApiHeaders.HEADER_UUID])
        assertEquals("Android", headers[ApiHeaders.HEADER_PLATFORM])
        assertEquals("zh", headers[ApiHeaders.HEADER_ACCEPT_LANGUAGE])
        assertEquals("Google", headers[ApiHeaders.HEADER_DEVICE_BRAND])
        assertEquals("Pixel", headers[ApiHeaders.HEADER_DEVICE_MODEL])
        assertEquals(6, headers.size)
    }

    @Test
    fun multipartDoesNotOverrideContentType() {
        val headers = ApiHeaders.commonHeaders(platform, contentType = null)

        assertNull(headers[ApiHeaders.HEADER_CONTENT_TYPE])
        assertEquals("uuid-123", headers[ApiHeaders.HEADER_UUID])
    }
}
