package com.example.mykmpdemo2.network

/**
 * 与平台无关的 token 持久化契约。
 * Android 使用 SharedPreferences 实现，iOS 可接入 NSUserDefaults/Keychain。
 */
interface TokenStore {
    fun load(): TokenInfo?
    fun save(token: TokenInfo)
    fun clear()
}

/** 内存实现，供单元测试或非持久化场景使用。 */
class InMemoryTokenStore : TokenStore {
    private var token: TokenInfo? = null

    override fun load(): TokenInfo? = token?.copy()

    override fun save(token: TokenInfo) {
        this.token = token.copy()
    }

    override fun clear() {
        token = null
    }
}
