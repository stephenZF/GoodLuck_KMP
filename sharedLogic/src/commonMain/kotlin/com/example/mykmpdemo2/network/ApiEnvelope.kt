package com.example.mykmpdemo2.network

import kotlinx.serialization.Serializable

/**
 * 通用响应信封。
 *
 * 所有业务接口共用此结构，避免每个接口都单独定义一份 XxxEnvelope。
 * [data] 保持可空，由各业务方法决定如何处理空数据。
 */
@Serializable
data class ApiEnvelope<T>(
    val code: Int? = null,
    val msg: String? = null,
    val data: T? = null,
)
