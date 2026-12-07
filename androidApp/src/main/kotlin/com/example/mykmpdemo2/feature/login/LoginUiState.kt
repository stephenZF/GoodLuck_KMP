package com.example.mykmpdemo2.feature.login

import androidx.annotation.StringRes
import com.example.mykmpdemo2.R
import com.example.mykmpdemo2.domain.model.User
import com.example.mykmpdemo2.domain.usecase.LoginFieldError

data class LoginFormUiState(
    @StringRes val accountError: Int? = null,
    @StringRes val passwordError: Int? = null,
) {
    val isValid: Boolean
        get() = accountError == null && passwordError == null
}

sealed interface LoginEffect {
    /** 登录成功后跳转到国家/国际区号列表，携带用户资料用于保存本地会话。 */
    data class NavigateToCountryCodes(val user: User) : LoginEffect
}

internal fun LoginFieldError?.toMessageRes(): Int? = when (this) {
    LoginFieldError.ACCOUNT_EMPTY -> R.string.login_error_account_empty
    LoginFieldError.PASSWORD_EMPTY -> R.string.login_error_password_empty
    LoginFieldError.PASSWORD_TOO_SHORT -> R.string.login_error_password_short
    null -> null
}
