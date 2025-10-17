package com.example.likenotion.data.repositories.impl

import android.util.Log
import com.example.likenotion.data.local.dao.UserDao
import com.example.likenotion.data.local.entities.UserEntity
import com.example.likenotion.data.mapper.toEntity
import com.example.likenotion.data.remote.api.ApiService
import com.example.likenotion.data.remote.connection.RetrofitClient
import com.example.likenotion.data.remote.dto.request.ChangePasswordRequest
import com.example.likenotion.data.remote.dto.request.LoginRequest
import com.example.likenotion.data.repositories.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class UserRepositoryImpl(
    private val apiService: ApiService,
    private val userDao: UserDao
) : UserRepository {

    companion object {
        private const val TAG = "UserRepositoryImpl"
        private const val LOGIN_TIMEOUT_MS = 10000L
    }

    override suspend fun login(username: String, password: String): Result<UserEntity> {
        return withContext(Dispatchers.IO) {
            try {
                val result = withTimeoutOrNull(LOGIN_TIMEOUT_MS) {
                    apiService.login(LoginRequest(username, password))
                }

                when {
                    result == null -> {
                        Result.failure(Exception("Tiempo de espera agotado"))
                    }
                    result.isSuccessful -> {
                        val responseBody = result.body()
                        responseBody?.let { loginResponse ->
                            val user = loginResponse.user.toEntity()
                            try {
                                val tokenManager = RetrofitClient.getTokenManager()
                                Log.d(TAG, "Token ${loginResponse.token}")
                                if (tokenManager != null && loginResponse.token.isNotBlank()) {
                                    tokenManager.saveToken(
                                        token = loginResponse.token,
                                        expiryTimeMillis = System.currentTimeMillis() + (24 * 60 * 60 * 1000) // 24 horas
                                    )
                                    Log.d(TAG, "Token guardado exitosamente")
                                } else {
                                    Log.w(TAG, "No se pudo guardar el token")
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Error guardando usuario: ${e.message}", e)
                                throw e

                            }
                            userDao.insertUser(user)
                            Result.success(user)
                        } ?: run {
                            Result.failure(Exception("Error interno"))
                        }
                    }
                    else -> {
                        val errorCode = result.code()
                        val errorBody = result.errorBody()?.string()

                        when (errorCode) {
                            403 -> Result.failure(Exception("Acceso denegado"))
                            404 -> Result.failure(Exception("Credenciales inválidas"))
                            in 500..599 -> Result.failure(Exception("Error interno"))
                            else -> {
                                val message = if (errorBody?.isNotEmpty() == true) {
                                    "Error $errorCode"
                                } else {
                                    "Error de conexión"
                                }
                                Result.failure(Exception(message))
                            }
                        }
                    }
                }
            } catch (e: UnknownHostException) {
                Log.e(TAG, "Unknown host: ${e.message}", e)
                Result.failure(Exception("Error de conexión"))
            } catch (e: SocketTimeoutException) {
                Log.e(TAG, "Socket timeout: ${e.message}", e)
                Result.failure(Exception("Tiempo de espera agotado"))
            } catch (e: IOException) {
                Log.e(TAG, "IO Exception: ${e.message}", e)
                Result.failure(Exception("Error de conexión: ${e.message}"))
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error: ${e.message}", e)
                Result.failure(Exception("Error interno"))
            }
        }
    }

    override suspend fun changePassword(
        userId: Int,
        currentPassword: String,
        newPassword: String
    ): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            Result.success(true)
        }
    }

    override suspend fun saveUser(user: UserEntity) {
        withContext(Dispatchers.IO) {
            try {
                userDao.insertUser(user)
            } catch (e: Exception) {
                Log.e(TAG, "Error guardando usuario: ${e.message}", e)
                throw e
            }
        }
    }

    override suspend fun updateUser(user: UserEntity) {
        withContext(Dispatchers.IO) {
            try {
                userDao.insertUser(user)
            } catch (e: Exception) {
                Log.e(TAG, "Error actualizando usuario: ${e.message}", e)
                throw e
            }
        }
    }

    override suspend fun getLoggedUser(): UserEntity? {
        return try{
            withContext(Dispatchers.IO) {
                userDao.getLoggedUser()
            }
        } catch (e: Exception){
            Log.e(TAG, "Error obteniendo usuario logueado: ${e.message}", e)
            null
        }


    }
    override suspend fun clearUser() {
        withContext(Dispatchers.IO) {
            try {
                userDao.clearUser()
            } catch (e: Exception) {
                Log.e(TAG, "Error limpiando usuarios: ${e.message}", e)
                throw e
            }
        }
    }
}
