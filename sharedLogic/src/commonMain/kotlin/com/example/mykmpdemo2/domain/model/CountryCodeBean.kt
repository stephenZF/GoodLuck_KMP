package com.example.mykmpdemo2.domain.model

import kotlinx.serialization.Serializable

/**
 * 国家/国际区号条目。
 *
 * 字段与参考工程保持一致，所有字段可空以兼容接口返回 null 或字段缺失的情况。
 */
@Serializable
data class CountryCodeBean(
    /** 英文首字母。 */
    val initial_en: String? = null,
    /** 中文拼音首字母。 */
    val initial_zh: String? = null,
    /** 国际代码。 */
    val international_code: String? = null,
    val id: Int? = null,
    /** 英文名称。 */
    val name_en: String? = null,
    /** 简体中文名称。 */
    val name_zh: String? = null,
    /** 繁体中文名称。 */
    val name_zh_tr: String? = null,
    /** 国际电话区号。 */
    val phone_code: String? = null,
)
