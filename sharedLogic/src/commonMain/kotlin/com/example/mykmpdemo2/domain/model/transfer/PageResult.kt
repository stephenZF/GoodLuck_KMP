package com.example.mykmpdemo2.domain.model.transfer

import kotlinx.serialization.Serializable

/** 通用分页响应，list 可空，避免服务端返回 null 时解析失败。 */
@Serializable
data class PageResult<T>(
    val page_num: Int = 0,
    val page_size: Int = 0,
    val total: Int = 0,
    val total_page: Int = 0,
    val list: List<T>? = null,
)
