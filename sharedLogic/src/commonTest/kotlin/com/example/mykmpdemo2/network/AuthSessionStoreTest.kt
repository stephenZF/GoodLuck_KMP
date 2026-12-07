package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.data.InMemoryAuthSessionStore
import com.example.mykmpdemo2.domain.model.AuthSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 登录会话存储与 token 可用性判断测试。 */
class AuthSessionStoreTest {

    @Test
    fun `会话保存后可读取`() {
        val store = InMemoryAuthSessionStore()
        val session = AuthSession(userId = "u1", account = "demo", displayName = "演示用户")
        store.save(session)
        assertEquals(session, store.load())
    }

    @Test
    fun `清除后会话为空`() {
        val store = InMemoryAuthSessionStore()
        store.save(AuthSession("u1", "demo", "演示用户"))
        store.clear()
        assertNull(store.load())
    }
}
