package com.example.mykmpdemo2.domain.repository

import com.example.mykmpdemo2.domain.model.User

interface AuthRepository {
    suspend fun login(account: String, password: String): User
    fun currentUser(): User?
}
