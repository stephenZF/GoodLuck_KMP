package com.example.mykmpdemo2.network

import com.example.mykmpdemo2.platform.PlatformLogLevel
import com.example.mykmpdemo2.platform.isDebugBuild
import com.example.mykmpdemo2.platform.monotonicMillis
import com.example.mykmpdemo2.platform.platformLog
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * 网络日志统一出口。
 *
 * debug 构建输出完整 URL、参数、请求体、响应体和耗时；请求头只输出 Authorization，
 * 不再全量打印其他 Header。release 构建只输出错误码。
 */
object ApiLogger {
    private const val TAG = "KMP-Network"

    fun request(
        method: String,
        path: String,
        parameters: Map<String, Any?> = emptyMap(),
        authorization: String? = null,
        body: String? = null,
    ) {
        if (!isDebugBuild) return
        platformLog(
            PlatformLogLevel.DEBUG,
            TAG,
            buildString {
                appendLine("──── 请求 ────")
                appendLine("method=$method path=$path")
                appendLine("query=${parameters.formatParameters()}")
                appendLine("Authorization=${authorization ?: "<未设置>"}")
                if (!body.isNullOrBlank()) appendLine("body=$body")
            },
        )
    }

    fun response(
        method: String,
        path: String,
        status: Int,
        startMillis: Long,
        rawBody: String,
        sensitiveBody: Boolean = false,
    ) {
        if (!isDebugBuild) return
        val duration = if (startMillis > 0) monotonicMillis() - startMillis else -1
        val safeBody = if (sensitiveBody) redactSensitiveJson(rawBody) else rawBody
        platformLog(
            PlatformLogLevel.DEBUG,
            TAG,
            buildString {
                appendLine("──── 响应 ────")
                appendLine("method=$method path=$path status=$status duration=${duration}ms")
                appendLine("body=$safeBody")
            },
        )
    }

    fun error(
        stage: String,
        code: ApiErrorCode,
        throwable: Throwable? = null,
        detail: String? = null,
    ) {
        if (!isDebugBuild) {
            platformLog(PlatformLogLevel.ERROR, TAG, "错误阶段=$stage 错误码=${code.value}")
            return
        }
        val message = buildString {
            append("错误阶段=$stage 错误码=${code.value}")
            if (!detail.isNullOrBlank()) append(" 详情=$detail")
            throwable?.let { appendLine().append(it.stackTraceToString()) }
        }
        platformLog(PlatformLogLevel.ERROR, TAG, message)
    }

    fun event(message: String) {
        if (isDebugBuild) platformLog(PlatformLogLevel.DEBUG, TAG, message)
    }

    private fun Map<String, Any?>.formatParameters(): String =
        entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
            "$key=$value"
        }

    /** 递归隐藏 token 字段，保证响应日志不泄露凭据。 */
    private fun redactSensitiveJson(raw: String): String = try {
        apiJson.parseToJsonElement(raw).redactSensitive().toString()
    } catch (_: Exception) {
        "{\"body\":\"<无法解析，已隐藏>\"}"
    }

    private fun JsonElement.redactSensitive(): JsonElement = when (this) {
        is JsonObject -> JsonObject(
            entries.associate { (key, value) ->
                key to if (key.equals("token", ignoreCase = true) ||
                    key.equals("authorization", ignoreCase = true)
                ) {
                    JsonPrimitive("***")
                } else {
                    value.redactSensitive()
                }
            },
        )
        is JsonArray -> JsonArray(map { it.redactSensitive() })
        else -> this
    }
}
