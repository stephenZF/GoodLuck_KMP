package com.example.mykmpdemo2.domain.model

import kotlinx.serialization.Serializable

/** 从登录用户生成需要持久化的会话资料。 */
fun User.toAuthSession(): AuthSession = AuthSession(
    userId = id,
    account = account,
    displayName = displayName,
)

/**
 * 本地保存的登录会话，只保留展示所需的账号资料。
 * token 由 TokenManager 单独持久化，两者共同决定冷启动是否需要重新登录。
 */
@Serializable
data class AuthSession(
    val userId: String,
    val account: String,
    val displayName: String,
)
