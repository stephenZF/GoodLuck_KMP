package com.example.mykmpdemo2.data.repository

import com.example.mykmpdemo2.domain.model.User
import com.example.mykmpdemo2.domain.repository.AuthRepository
import kotlinx.coroutines.delay

/**
 * 内存版演示实现，生产环境应替换为真实网络仓储。
 */
class DemoAuthRepository : AuthRepository {
    private var currentUser: User? = null

    override suspend fun login(account: String, password: String): User {
        delay(700)
        if (password != DEMO_PASSWORD) {
            throw IllegalArgumentException("账号或密码错误（演示密码：$DEMO_PASSWORD）")
        }
        val user = User(
            id = "user_${account.hashCode()}",
            account = account,
            displayName = account,
        )
        currentUser = user
        return user
    }

    override fun currentUser(): User? = currentUser

    companion object {
        const val DEMO_PASSWORD = "123456"
    }
}
