package com.example.mykmpdemo2.domain.usecase

enum class LoginFieldError {
    ACCOUNT_EMPTY,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
}

data class LoginValidationResult(
    val accountError: LoginFieldError? = null,
    val passwordError: LoginFieldError? = null,
) {
    val isValid: Boolean
        get() = accountError == null && passwordError == null
}

/**
 * 与平台无关的表单校验；UI 层负责把枚举映射为本地化文案。
 */
object LoginValidator {
    const val MIN_PASSWORD_LENGTH = 6

    fun validate(account: String, password: String): LoginValidationResult {
        val accountError = if (account.isBlank()) LoginFieldError.ACCOUNT_EMPTY else null
        val passwordError = when {
            password.isEmpty() -> LoginFieldError.PASSWORD_EMPTY
            password.length < MIN_PASSWORD_LENGTH -> LoginFieldError.PASSWORD_TOO_SHORT
            else -> null
        }
        return LoginValidationResult(accountError, passwordError)
    }
}
