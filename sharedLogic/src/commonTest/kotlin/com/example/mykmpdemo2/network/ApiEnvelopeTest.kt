package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.domain.model.CountryCodeBean
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 通用响应信封反序列化测试。 */
class ApiEnvelopeTest {

    @Test
    fun genericEnvelopeKeepsNullableData() {
        val raw = """
            {"code":0,"msg":"","data":{"A":[{"id":1,"name_zh":"阿根廷","initial_zh":"A"}],"B":null}}
        """.trimIndent()

        val envelope = apiJson.decodeFromString<ApiEnvelope<Map<String, List<CountryCodeBean?>?>>>(raw)

        assertEquals(0, envelope.code)
        assertEquals(1, envelope.data?.get("A")?.size)
        assertEquals("阿根廷", envelope.data?.get("A")?.first()?.name_zh)
        assertNull(envelope.data?.get("B"))
    }

    @Test
    fun nullDataIsAllowed() {
        val envelope = apiJson.decodeFromString<ApiEnvelope<String>>(
            """{"code":100000,"msg":"失败","data":null}""",
        )

        assertEquals(100000, envelope.code)
        assertNull(envelope.data)
    }
}
