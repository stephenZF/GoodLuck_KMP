package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.currentEpochSeconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.min

/**
 * token 状态管理，Android 与 iOS 共用。
 *
 * 负责：缓存 token、判断有效期、单飞刷新、格式化 Authorization 请求头。
 * 非法时间字段会在写入缓存前被归一化，避免一次脏数据导致每次请求都刷新。
 */
class TokenManager(
    private val store: TokenStore,
    private val remote: TokenRemoteDataSource,
    private val clock: () -> Long = ::currentEpochSeconds,
    private val refreshSkewSeconds: Long = ApiConfig.REFRESH_SKEW_SECONDS,
) {
    private val refreshMutex = Mutex()

    init {
        // 启动时修正历史脏数据，保证一次异常缓存不会造成死循环。
        store.load()?.let { cached ->
            val normalized = normalize(cached)
            if (normalized != cached) {
                store.save(normalized)
                ApiLogger.event("已修正本地缓存中的 token 有效期字段")
            }
        }
    }

    /**
     * 返回 Authorization 请求头；无缓存、已过期或即将过期时自动刷新。
     * [forceRefresh] 用于服务端明确返回 token 失效后的强制刷新。
     */
    suspend fun authorizationHeader(forceRefresh: Boolean = false): String {
        if (!forceRefresh) {
            store.load()?.let { cached ->
                if (isUsable(cached)) return toHeaderValue(cached)
            }
        }

        return refreshMutex.withLock {
            if (!forceRefresh) {
                store.load()?.let { cached ->
                    if (isUsable(cached)) return@withLock toHeaderValue(cached)
                }
            }
            refreshAndCache(forceRefresh)
        }
    }

    /** 清除缓存，下一次请求必须重新获取 token。 */
    suspend fun invalidate() = refreshMutex.withLock {
        store.clear()
        ApiLogger.event("token 缓存已清除")
    }

    /** 读取当前缓存但不触发刷新。 */
    fun peek(): TokenInfo? = store.load()

    /** 本地 token 是否仍可用；用于冷启动时判断是否需要重新登录。 */
    fun hasUsableToken(): Boolean = store.load()?.let(::isUsable) ?: false

    private suspend fun refreshAndCache(forceRefresh: Boolean): String {
        val fresh = try {
            if (forceRefresh) remote.refreshToken() else remote.getToken()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: TokenRefreshException) {
            ApiLogger.error("刷新 token", error.code, error, error.message)
            throw error
        } catch (error: Exception) {
            val apiError = TokenRefreshException("获取 token 失败：${error.message ?: "网络异常"}", error)
            ApiLogger.error("刷新 token", apiError.code, error, apiError.message)
            throw apiError
        }

        val normalized = normalize(fresh)
        if (normalized.token.isNullOrBlank()) {
            val apiError = TokenRefreshException("获取 token 失败：token 为空")
            ApiLogger.error("校验 token", apiError.code, null, apiError.message)
            throw apiError
        }
        store.save(normalized)
        ApiLogger.event(if (forceRefresh) "token 强制刷新完成" else "token 首次获取完成")
        return toHeaderValue(normalized)
    }

    /** 把服务端返回的时间字段归一化成可用的绝对过期秒数。 */
    private fun normalize(info: TokenInfo): TokenInfo {
        val expiry = resolveExpiry(info, clock())
        return if (expiry != info.expires_at) info.copy(expires_at = expiry) else info
    }

    private fun isUsable(info: TokenInfo): Boolean {
        if (info.token.isNullOrBlank()) return false
        val expiry = info.expires_at ?: return false
        return expiry > clock() + refreshSkewSeconds
    }

    private fun resolveExpiry(info: TokenInfo, now: Long): Long {
        info.expires_at?.let { raw ->
            // 大于该阈值视为毫秒时间戳。
            if (raw > 10_000_000_000L) return raw / 1000
            if (raw > 0) return raw
        }
        info.expires_in?.let { raw ->
            val seconds = raw.trim().toLongOrNull()
            if (seconds != null && seconds > 0) return now + min(seconds, Int.MAX_VALUE.toLong())
        }
        return now + ApiConfig.FALLBACK_EXPIRES_IN_SECONDS
    }

    /** 接口可能直接返回带前缀的 token，避免重复拼接 Bearer。 */
    private fun toHeaderValue(info: TokenInfo): String {
        val token = requireNotNull(info.token) { "token 不能为空" }
        if (token.startsWith(ApiConfig.BEARER_PREFIX, ignoreCase = true) ||
            token.startsWith(ApiConfig.BASIC_PREFIX, ignoreCase = true)
        ) {
            return token
        }
        return "${ApiConfig.BEARER_PREFIX}$token"
    }
}
