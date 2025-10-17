package com.example.likenotion.data.remote.interceptors

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private const val TAG = "AuthInterceptor"
    }

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        Log.d(TAG, "=== INTERCEPTING REQUEST ===")
        Log.d(TAG, "URL: ${originalRequest.url}")
        Log.d(TAG, "Method: ${originalRequest.method}")

        try {
            val requestPath = originalRequest.url.encodedPath
            val isLoginRequest = requestPath.contains("login")
            val isRefreshRequest = requestPath.contains("refresh-token")

            Log.d(TAG, "Path: $requestPath")
            Log.d(TAG, "Is Login: $isLoginRequest")
            Log.d(TAG, "Is Refresh: $isRefreshRequest")

            // No agregar auth a login y refresh
            if (isLoginRequest || isRefreshRequest) {
                Log.d(TAG, "Saltando auth para request de login/refresh")
                return chain.proceed(originalRequest)
            }

            val token = tokenManager.getToken()
            Log.d(TAG, "Token disponible: ${if (token.isNullOrBlank()) "NO" else "SI (${token.take(10)}...)"}")

            val requestWithToken = if (!token.isNullOrBlank()) {
                Log.d(TAG, "Agregando header Authorization")
                originalRequest.newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            } else {
                Log.w(TAG, "No hay token, enviando request sin Authorization")
                originalRequest
            }

            // Ejecutar request
            Log.d(TAG, "Ejecutando request...")
            val response = chain.proceed(requestWithToken)

            Log.d(TAG, "Response code: ${response.code}")
            Log.d(TAG, "Response success: ${response.isSuccessful}")

            if (response.code == 401) {
                Log.w(TAG, "Request devolvió 401 - Token expirado o inválido")
            }

            return response

        } catch (e: Exception) {
            Log.e(TAG, "Error en AuthInterceptor: ${e.message}", e)
            return chain.proceed(originalRequest)
        }
    }
}