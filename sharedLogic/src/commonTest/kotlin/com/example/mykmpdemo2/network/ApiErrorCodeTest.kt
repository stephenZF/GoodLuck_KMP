package com.example.mykmpdemo2.network

import kotlin.test.Test
import kotlin.test.assertEquals

/** 统一错误码映射测试。 */
class ApiErrorCodeTest {

    @Test
    fun businessCodesAreMappedToUnifiedCodes() {
        assertEquals(ApiErrorCode.TOKEN_INVALID, ApiErrorCode.fromBusiness(100200))
        assertEquals(ApiErrorCode.TIMEOUT, ApiErrorCode.fromBusiness(10104))
        assertEquals(ApiErrorCode.BUSINESS_ERROR, ApiErrorCode.fromBusiness(123456))
        assertEquals(ApiErrorCode.BUSINESS_ERROR, ApiErrorCode.fromBusiness(null))
    }

    @Test
    fun httpStatusesAreMappedToUnifiedCodes() {
        assertEquals(ApiErrorCode.HTTP_CLIENT, ApiErrorCode.fromHttp(400))
        assertEquals(ApiErrorCode.HTTP_SERVER, ApiErrorCode.fromHttp(503))
        assertEquals(ApiErrorCode.HTTP_ERROR, ApiErrorCode.fromHttp(302))
    }
}
