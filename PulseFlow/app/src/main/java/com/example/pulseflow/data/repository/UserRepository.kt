package com.example.pulseflow.data.repository

import com.example.pulseflow.data.local.UserDao
import com.example.pulseflow.data.local.UserEntity

class UserRepository(private val userDao: UserDao) {

    suspend fun register(username: String, email: String, password: String): Result<UserEntity> {
        return try {
            val existing = userDao.getUserByEmail(email)
            if (existing != null) {
                Result.failure(Exception("Пользователь с таким email уже существует"))
            } else {
                val user = UserEntity(username = username, email = email, password = password)
                userDao.registerUser(user)
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        return try {
            val user = userDao.loginUser(email, password)
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Неверный email или пароль"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}