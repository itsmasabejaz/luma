package com.paandaaa.luma.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.paandaaa.luma.data.local.UserDao
import com.paandaaa.luma.data.local.UserEntity
import com.paandaaa.luma.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userDao: UserDao
) : AuthRepository {

    private val prefs: SharedPreferences = context.getSharedPreferences("luma_auth_prefs", Context.MODE_PRIVATE)

    override suspend fun register(username: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (username.isBlank() || password.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Username and password cannot be empty"))
            }

            val existing = userDao.getUserByUsername(username)
            if (existing != null) {
                return@withContext Result.failure(IllegalArgumentException("Username already exists"))
            }

            val passwordHash = password.sha256()
            val user = UserEntity(username = username, passwordHash = passwordHash)
            val id = userDao.registerUser(user)

            if (id > -1) {
                // Auto-login after successful registration
                prefs.edit().putString("logged_in_user", username).apply()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Registration failed in database"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(username: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (username.isBlank() || password.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Username and password cannot be empty"))
            }

            val user = userDao.getUserByUsername(username)
                ?: return@withContext Result.failure(IllegalArgumentException("User does not exist"))

            val passwordHash = password.sha256()
            if (user.passwordHash == passwordHash) {
                prefs.edit().putString("logged_in_user", username).apply()
                Result.success(Unit)
            } else {
                Result.failure(IllegalArgumentException("Incorrect password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): String? = withContext(Dispatchers.IO) {
        prefs.getString("logged_in_user", null)
    }

    override suspend fun logout() = withContext(Dispatchers.IO) {
        prefs.edit().remove("logged_in_user").apply()
    }

    private fun String.sha256(): String {
        val bytes = this.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}
