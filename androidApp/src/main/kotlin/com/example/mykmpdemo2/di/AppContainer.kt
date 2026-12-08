package com.example.mykmpdemo2.di

import android.content.Context
import com.example.mykmpdemo2.BuildConfig
import com.example.mykmpdemo2.data.AuthSessionStore
import com.example.mykmpdemo2.data.AuthSessionStoreAndroid
import com.example.mykmpdemo2.data.DataManager
import com.example.mykmpdemo2.data.TokenStoreAndroid
import com.example.mykmpdemo2.domain.model.AuthSession
import com.example.mykmpdemo2.network.ApiClient
import com.example.mykmpdemo2.network.ApiRequestExecutor
import com.example.mykmpdemo2.network.KtorTokenRemoteDataSource
import com.example.mykmpdemo2.network.TokenInfo
import com.example.mykmpdemo2.network.TokenManager
import com.example.mykmpdemo2.platform.createHttpClient
import com.example.mykmpdemo2.platform.currentEpochSeconds

/**
 * 手动依赖注入容器，只负责装配共享网络层与本地会话存储。
 *
 * 这里不认识任何具体业务接口：页面通过通用 ViewModel 工厂自行组合所需依赖，
 * 因此新增列表接口时无需修改本容器。
 */
object AppContainer {
    private var clientInstance: ApiClient? = null
    private var dataManagerInstance: DataManager? = null
    private var tokenManagerInstance: TokenManager? = null
    private var sessionStoreInstance: AuthSessionStore? = null

    /** 供接口测试页直接调用通用请求层。 */
    val apiClient: ApiClient
        get() = requireNotNull(clientInstance) { "必须先调用 AppContainer.init(context)" }

    /** 共享数据层门面，业务页面通过它访问各列表接口。 */
    val dataManager: DataManager
        get() = requireNotNull(dataManagerInstance) { "必须先调用 AppContainer.init(context)" }

    val tokenManager: TokenManager
        get() = requireNotNull(tokenManagerInstance) { "必须先调用 AppContainer.init(context)" }

    val sessionStore: AuthSessionStore
        get() = requireNotNull(sessionStoreInstance) { "必须先调用 AppContainer.init(context)" }

    fun init(context: Context) {
        if (dataManagerInstance != null) return

        val store = TokenStoreAndroid(context)
        val staticToken = BuildConfig.COUNTRY_CODES_TOKEN
        if (staticToken.isNotBlank() && store.load()?.token.isNullOrBlank()) {
            // 构建参数注入的 token 仅用于本地调试；正常流程由 token 接口获取。
            store.save(
                TokenInfo(
                    token = staticToken,
                    expires_at = currentEpochSeconds() + 3600,
                    expires_in = "3600",
                ),
            )
        }

        val httpClient = createHttpClient(BuildConfig.API_BASE_URL)
        val tokenManager = TokenManager(store, KtorTokenRemoteDataSource(httpClient))
        val client = ApiClient(ApiRequestExecutor(httpClient, tokenManager))
        clientInstance = client
        dataManagerInstance = DataManager(client)
        tokenManagerInstance = tokenManager
        sessionStoreInstance = AuthSessionStoreAndroid(context)
    }

    /** 冷启动判断：本地有登录会话且 token 仍可用时直接进主页。 */
    fun hasValidSession(): Boolean =
        sessionStore.load() != null && tokenManager.hasUsableToken()

    fun currentSession(): AuthSession? = sessionStore.load()

    /** 登录态彻底失效时清除本地会话与 token，下次启动回到登录页。 */
    suspend fun clearSession() {
        sessionStore.clear()
        tokenManager.invalidate()
    }
}
