package com.example.mykmpdemo2.network

import kotlinx.serialization.json.Json

/** token、业务接口与本地缓存共用的 JSON 配置。 */
val apiJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    isLenient = true
}
