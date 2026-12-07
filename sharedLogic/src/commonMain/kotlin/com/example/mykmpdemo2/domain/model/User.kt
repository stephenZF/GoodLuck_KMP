package com.example.mykmpdemo2.domain.model

/**
 * 已登录用户；放在 commonMain 中供各端复用同一契约。
 */
data class User(
    val id: String,
    val account: String,
    val displayName: String,
)
