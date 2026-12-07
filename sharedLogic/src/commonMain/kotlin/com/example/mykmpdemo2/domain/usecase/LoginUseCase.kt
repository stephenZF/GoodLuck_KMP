package com.example.mykmpdemo2.domain.usecase

import com.example.mykmpdemo2.domain.model.User
import com.example.mykmpdemo2.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(account: String, password: String): User {
        val validation = LoginValidator.validate(account, password)
        require(validation.isValid) { "登录信息校验失败" }
        return authRepository.login(account.trim(), password)
    }
}
