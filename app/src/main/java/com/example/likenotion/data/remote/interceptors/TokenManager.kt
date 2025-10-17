package com.example.likenotion.data.remote.interceptors

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import androidx.security.crypto.MasterKeys.AES256_GCM_SPEC

class TokenManager(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "secure_prefs"
        private const val TOKEN_KEY = "auth_token"
        private const val TOKEN_EXPIRY_KEY = "token_expiry"
    }

    private val sharedPreferences: SharedPreferences by lazy {
        try {
            Log.d("TokenManager", "Creando instancia de EncryptedSharedPreferences")
            val masterKeyAlias = MasterKeys.getOrCreate(AES256_GCM_SPEC)
            //val masterKey = MasterKey.Builder(context)
            EncryptedSharedPreferences.create(
                PREFS_NAME,
                masterKeyAlias,
                context,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveToken(token: String, expiryTimeMillis: Long = 0L) {
        sharedPreferences.edit {
            putString(TOKEN_KEY, token)
                .putLong(TOKEN_EXPIRY_KEY, expiryTimeMillis)
        }
    }

    fun getToken(): String? {
        return sharedPreferences.getString(TOKEN_KEY, null)
    }

    fun isTokenValid(): Boolean {
        val token = getToken()
        if (token.isNullOrBlank()) return false

        val expiryTime = sharedPreferences.getLong(TOKEN_EXPIRY_KEY, 0L)
        return if (expiryTime > 0) {
            System.currentTimeMillis() < expiryTime
        } else {
            true
        }
    }

    fun clearToken() {
        sharedPreferences.edit {
            remove(TOKEN_KEY)
                .remove(TOKEN_EXPIRY_KEY)
        }
    }

    fun hasToken(): Boolean {
        return !getToken().isNullOrBlank()
    }
}