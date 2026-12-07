package com.example.mykmpdemo2.data

import android.content.Context
import com.example.mykmpdemo2.network.TokenInfo
import com.example.mykmpdemo2.network.TokenStore
import com.example.mykmpdemo2.network.apiJson

/** 基于 SharedPreferences 的 token 缓存；iOS 可提供自己的 TokenStore 实现。 */
class TokenStoreAndroid(context: Context) : TokenStore {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun load(): TokenInfo? {
        val raw = preferences.getString(KEY_TOKEN, null) ?: return null
        return try {
            apiJson.decodeFromString<TokenInfo>(raw)
        } catch (_: Exception) {
            preferences.edit().remove(KEY_TOKEN).apply()
            null
        }
    }

    override fun save(token: TokenInfo) {
        preferences.edit()
            .putString(KEY_TOKEN, apiJson.encodeToString(token))
            .apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY_TOKEN).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "mykmpdemo2_auth"
        const val KEY_TOKEN = "token_info"
    }
}
