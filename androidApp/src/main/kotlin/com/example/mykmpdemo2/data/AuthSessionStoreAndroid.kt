package com.example.mykmpdemo2.data

import android.content.Context
import com.example.mykmpdemo2.domain.model.AuthSession
import com.example.mykmpdemo2.network.apiJson

/** 基于 SharedPreferences 的登录会话存储。 */
class AuthSessionStoreAndroid(context: Context) : AuthSessionStore {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun load(): AuthSession? {
        val raw = preferences.getString(KEY_SESSION, null) ?: return null
        return try {
            apiJson.decodeFromString<AuthSession>(raw)
        } catch (_: Exception) {
            preferences.edit().remove(KEY_SESSION).apply()
            null
        }
    }

    override fun save(session: AuthSession) {
        preferences.edit()
            .putString(KEY_SESSION, apiJson.encodeToString(session))
            .apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY_SESSION).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "mykmpdemo2_auth"
        const val KEY_SESSION = "auth_session"
    }
}
