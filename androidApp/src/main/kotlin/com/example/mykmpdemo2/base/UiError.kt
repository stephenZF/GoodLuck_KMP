package com.example.mykmpdemo2.base

import com.example.mykmpdemo2.network.ApiErrorCode
import com.example.mykmpdemo2.network.ApiException

/**
 * UI 层错误模型。
 *
 * 网络异常只保留错误码，展示时由 [ErrorMessageMapper] 映射为本地化文案；
 * [cause] 仅供日志排查，禁止直接展示。
 */
data class UiError(
    val message: String = "",
    val code: ApiErrorCode? = null,
    val cause: Throwable? = null,
) {
    companion object {
        fun from(throwable: Throwable, fallbackMessage: String = ""): UiError {
            val apiError = throwable as? ApiException
            return UiError(
                message = if (apiError == null) {
                    throwable.message?.takeIf { it.isNotBlank() } ?: fallbackMessage
                } else {
                    ""
                },
                code = apiError?.code,
                cause = throwable,
            )
        }
    }
}
