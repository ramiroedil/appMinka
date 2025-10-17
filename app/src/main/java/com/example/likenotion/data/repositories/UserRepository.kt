package com.example.likenotion.data.repositories

import com.example.likenotion.data.local.entities.UserEntity

interface UserRepository {
    suspend fun login(username: String, password: String): Result<UserEntity>
    suspend fun saveUser(user: UserEntity)
    suspend fun getLoggedUser(): UserEntity?
    suspend fun clearUser()
    suspend fun changePassword(userId: Int, currentPassword: String, newPassword: String): Result<Boolean>
    suspend fun updateUser(user: UserEntity)
}
