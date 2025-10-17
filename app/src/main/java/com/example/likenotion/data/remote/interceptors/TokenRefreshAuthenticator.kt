package com.example.likenotion.data.remote.interceptors

import android.util.Log
import com.example.likenotion.data.remote.api.ApiService
import com.example.likenotion.data.remote.dto.request.RefreshtokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenRefreshAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiService: ApiService
) : Authenticator {

    companion object {
        private const val TAG = "TokenRefreshAuthenticator"
        @Volatile
        private var isRefreshing = false
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        Log.d(TAG, "Authenticate llamado - Response code: ${response.code}")

        // Solo procesar errores 401 (Unauthorized)
        if (response.code != 401) {
            Log.d(TAG, "No es error 401, ignorando")
            return null
        }

        // Evitar refreshes múltiples simultáneos
        synchronized(this) {
            if (isRefreshing) {
                Log.d(TAG, "Ya hay un refresh en progreso, cancelando...")
                return null
            }
            isRefreshing = true
            Log.d(TAG, "Iniciando proceso de refresh token...")
        }

        return try {
            runBlocking {
                val currentToken = tokenManager.getToken()
                Log.d(TAG, "Token actual: ${if (currentToken.isNullOrBlank()) "VACIO" else "EXISTE (${currentToken?.take(10)}...)"}")

                if (!currentToken.isNullOrBlank()) {
                    try {
                        Log.d(TAG, "Enviando request de refresh token...")

                        val refreshRequest = RefreshtokenRequest(currentToken)
                        val refreshResponse = refreshApiService.refreshToken(refreshRequest)

                        Log.d(TAG, "Respuesta refresh - Success: ${refreshResponse.isSuccessful}, Code: ${refreshResponse.code()}")

                        if (refreshResponse.isSuccessful) {
                            val responseBody = refreshResponse.body()
                            val newToken = responseBody?.token

                            Log.d(TAG, "Nuevo token: ${if (newToken.isNullOrBlank()) "VACIO" else "RECIBIDO (${newToken.take(10)}...)"}")

                            if (!newToken.isNullOrBlank()) {
                                // Calcular tiempo de expiración
                                val expiresIn = responseBody.expiresIn ?: 0L
                                val expiryTime = if (expiresIn > 0) {
                                    System.currentTimeMillis() + (expiresIn * 1000)
                                } else {
                                    0L
                                }

                                // Guardar nuevo token
                                tokenManager.saveToken(newToken, expiryTime)
                                Log.d(TAG, "Token actualizado correctamente")

                                // Recrear el request original con el nuevo token
                                val newRequest = response.request.newBuilder()
                                    .header("Authorization", "Bearer $newToken")
                                    .build()

                                Log.d(TAG, "Request recreado con nuevo token")
                                return@runBlocking newRequest
                            } else {
                                Log.w(TAG, "Respuesta de refresh no contiene token válido")
                                tokenManager.clearToken()
                                return@runBlocking null
                            }
                        } else {
                            Log.w(TAG, "Refresh token falló - Code: ${refreshResponse.code()}")
                            if (refreshResponse.code() == 401 || refreshResponse.code() == 403) {
                                Log.w(TAG, "Token de refresh inválido, limpiando tokens")
                                tokenManager.clearToken()
                            }
                            return@runBlocking null
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error durante refresh token: ${e.message}", e)
                        tokenManager.clearToken()
                        return@runBlocking null
                    }
                } else {
                    Log.w(TAG, "No hay token para hacer refresh")
                    return@runBlocking null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en authenticate: ${e.message}", e)
            return null
        } finally {
            isRefreshing = false
            Log.d(TAG, "Proceso de refresh completado")
        }
    }
}