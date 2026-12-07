package com.example.mykmpdemo2.data

import com.example.mykmpdemo2.domain.model.AuthSession

/**
 * 登录会话的持久化契约。
 * 与 TokenStore 分开存放：会话描述“谁登录了”，token 描述“还能不能访问接口”。
 */
interface AuthSessionStore {
    fun load(): AuthSession?
    fun save(session: AuthSession)
    fun clear()
}

/** 内存实现，供单元测试使用。 */
class InMemoryAuthSessionStore : AuthSessionStore {
    private var session: AuthSession? = null

    override fun load(): AuthSession? = session

    override fun save(session: AuthSession) {
        this.session = session
    }

    override fun clear() {
        session = null
    }
}
