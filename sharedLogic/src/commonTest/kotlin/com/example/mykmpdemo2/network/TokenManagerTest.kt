package com.example.mykmpdemo2.network

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TokenManagerTest {

    private class FakeRemote(
        var token: String = "abc123",
        var expiresIn: String? = "3600",
        var expiresAt: Long? = null,
        var delayMs: Long = 0,
        var failWith: Throwable? = null,
    ) : TokenRemoteDataSource {
        var callCount = 0
            private set

        override suspend fun getToken(): TokenInfo = fetch()

        override suspend fun refreshToken(): TokenInfo = fetch()

        private suspend fun fetch(): TokenInfo {
            callCount++
            delay(delayMs)
            failWith?.let { throw it }
            return TokenInfo(token = token, expires_at = expiresAt, expires_in = expiresIn)
        }
    }

    @Test
    fun emptyTokenIsFetchedAndCached() = runTest {
        val store = InMemoryTokenStore()
        val remote = FakeRemote()
        val manager = TokenManager(store, remote, clock = { 1000 })

        assertEquals("Bearer abc123", manager.authorizationHeader())
        assertEquals("Bearer abc123", manager.authorizationHeader())
        assertEquals(1, remote.callCount)
        assertNotNull(store.load())
    }

    @Test
    fun alreadyBearerPrefixedTokenIsNotDoublePrefixed() = runTest {
        val store = InMemoryTokenStore()
        val remote = FakeRemote(token = "Bearer already")
        val manager = TokenManager(store, remote, clock = { 1000 })

        assertEquals("Bearer already", manager.authorizationHeader())
    }

    @Test
    fun expiredExpiresAtTriggersRefresh() = runTest {
        val store = InMemoryTokenStore().apply {
            save(TokenInfo(token = "old", expires_at = 900, expires_in = "3600"))
        }
        val remote = FakeRemote(token = "new")
        // 提前刷新窗口为 300 秒，当前时间 1000 秒时，过期时间 900 秒已失效
        val manager = TokenManager(store, remote, clock = { 1000 })

        assertEquals("Bearer new", manager.authorizationHeader())
        assertEquals(1, remote.callCount)
    }

    @Test
    fun missingAndMalformedExpiryGetSafeFallback() = runTest {
        for (badValue in listOf(null, "", "not-a-number", "0", "-10")) {
            val store = InMemoryTokenStore()
            val remote = FakeRemote(expiresIn = badValue, expiresAt = null)
            val manager = TokenManager(store, remote, clock = { 1000 })

            assertEquals("Bearer abc123", manager.authorizationHeader())
            val cached = store.load()
            assertNotNull(cached)
            assertTrue(cached.expires_at!! > 1000, "expiry should be in the future for $badValue")
            assertEquals("Bearer abc123", manager.authorizationHeader())
            assertEquals(1, remote.callCount, "fallback expiry should avoid a refresh per request")
        }
    }

    @Test
    fun millisecondsExpiryIsConvertedToSeconds() = runTest {
        val store = InMemoryTokenStore().apply {
            save(TokenInfo(token = "毫秒", expires_at = 5_000_000_000_000L))
        }
        val remote = FakeRemote()
        val manager = TokenManager(store, remote, clock = { 1000 })

        assertEquals("Bearer 毫秒", manager.authorizationHeader())
        assertEquals(0, remote.callCount)
    }

    @Test
    fun refreshFailurePropagatesAndKeepsOldToken() = runTest {
        val store = InMemoryTokenStore().apply {
            save(TokenInfo(token = "old", expires_at = 500, expires_in = "10"))
        }
        val remote = FakeRemote(failWith = TokenRefreshException("刷新失败"))
        val manager = TokenManager(store, remote, clock = { 1000 })

        val error = assertFailsWith<TokenRefreshException> { manager.authorizationHeader() }
        assertEquals("刷新失败", error.message)
        assertEquals("old", store.load()?.token)
    }

    @Test
    fun forceRefreshBypassesCachedToken() = runTest {
        val store = InMemoryTokenStore().apply {
            save(TokenInfo(token = "old", expires_at = 99999, expires_in = "3600"))
        }
        val remote = FakeRemote(token = "fresh")
        val manager = TokenManager(store, remote, clock = { 1000 })

        assertEquals("Bearer fresh", manager.authorizationHeader(forceRefresh = true))
        assertEquals(1, remote.callCount)
    }

    @Test
    fun md5MatchesKnownVectors() {
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", Md5.hex(""))
        assertEquals("900150983cd24fb0d6963f7d28e17f72", Md5.hex("abc"))
    }

    @Test
    fun concurrentCallersShareOneRefresh() = runTest {
        val store = InMemoryTokenStore()
        val remote = FakeRemote(delayMs = 50)
        val manager = TokenManager(store, remote, clock = { 1000 })

        val results = (1..8).map {
            async { manager.authorizationHeader() }
        }.awaitAll()

        assertTrue(results.all { it == "Bearer abc123" })
        assertEquals(1, remote.callCount)
    }
}
