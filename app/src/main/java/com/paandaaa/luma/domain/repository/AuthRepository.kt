package com.paandaaa.luma.domain.repository

interface AuthRepository {
    suspend fun register(username: String, password: String): Result<Unit>
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun getCurrentUser(): String?
    suspend fun logout()
}
