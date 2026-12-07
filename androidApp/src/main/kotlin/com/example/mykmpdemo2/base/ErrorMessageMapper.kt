package com.example.mykmpdemo2.base

import android.content.Context
import androidx.annotation.StringRes
import com.example.mykmpdemo2.R
import com.example.mykmpdemo2.network.ApiErrorCode

/**
 * 错误码到 Android 字符串资源的映射。
 *
 * 共享层不携带任何展示文案；多语言由各端的资源文件负责，调用方只展示映射后的本地化文案。
 */
object ErrorMessageMapper {
    @StringRes
    fun resId(code: ApiErrorCode): Int = when (code) {
        ApiErrorCode.TOKEN_INVALID -> R.string.error_token_invalid
        ApiErrorCode.TOKEN_REFRESH_FAILED -> R.string.error_token_refresh
        ApiErrorCode.NO_PERMISSION -> R.string.error_no_permission
        ApiErrorCode.LOGIN_INVALID -> R.string.error_login_invalid
        ApiErrorCode.IP_FORBIDDEN -> R.string.error_ip_forbidden
        ApiErrorCode.RATE_LIMITED -> R.string.error_rate_limited
        ApiErrorCode.MISSING_PARAMETER -> R.string.error_missing_parameter
        ApiErrorCode.ACCOUNT_DISABLED -> R.string.error_account_disabled
        ApiErrorCode.NO_NETWORK -> R.string.error_no_network
        ApiErrorCode.TIMEOUT -> R.string.error_timeout
        ApiErrorCode.HTTP_CLIENT -> R.string.error_http_client
        ApiErrorCode.HTTP_SERVER -> R.string.error_http_server
        ApiErrorCode.HTTP_ERROR -> R.string.error_http_error
        ApiErrorCode.PARSE_ERROR -> R.string.error_parse
        ApiErrorCode.BUSINESS_ERROR -> R.string.error_business
        ApiErrorCode.SUCCESS, ApiErrorCode.UNKNOWN -> R.string.error_unknown
    }
}

/** 优先按错误码取本地化文案，非网络异常才回退到调用方传入的安全文案。 */
fun UiError.displayMessage(context: Context): String {
    code?.let { return context.getString(ErrorMessageMapper.resId(it)) }
    return message.takeIf { it.isNotBlank() } ?: context.getString(R.string.error_unknown)
}
