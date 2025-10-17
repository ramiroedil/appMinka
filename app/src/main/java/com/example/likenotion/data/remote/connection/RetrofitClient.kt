package com.example.likenotion.data.remote.connection

import android.content.Context
import android.util.Log
import com.example.likenotion.config.AppConfig.BASE_URL
import com.example.likenotion.data.remote.api.ApiService
import com.example.likenotion.data.remote.interceptors.AuthInterceptor
import com.example.likenotion.data.remote.interceptors.TokenManager
import com.example.likenotion.data.remote.interceptors.TokenRefreshAuthenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object RetrofitClient {
    private const val TAG = "RetrofitClient"
    private var retrofit: Retrofit? = null
    private var refreshRetrofit: Retrofit? = null
    private var tokenManager: TokenManager? = null

    fun initialize(context: Context) {
        tokenManager = TokenManager(context)
        Log.d(TAG, "TokenManager inicializado")
    }

    fun createApiService(baseUrl: String = BASE_URL): ApiService {
        Log.d(TAG, "Creando ApiService con baseUrl: $baseUrl")
        return getRetrofitInstance(baseUrl).create(ApiService::class.java)
    }

    private fun getRetrofitInstance(baseUrl: String = BASE_URL): Retrofit {
        if (retrofit == null || retrofit!!.baseUrl().toString() != baseUrl) {
            Log.d(TAG, "Creando nueva instancia de Retrofit")
            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(createOkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!
    }

    private fun createOkHttpClient(): OkHttpClient {
        try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            val builder = OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)

            val loggingInterceptor = HttpLoggingInterceptor { message ->
                Log.d("OkHttp", message)
            }.apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(loggingInterceptor)

            tokenManager?.let { tm ->
                Log.d(TAG, "Agregando interceptors de auth")
                builder.addInterceptor(AuthInterceptor(tm))

                val refreshApiService = createRefreshApiService()
                builder.authenticator(TokenRefreshAuthenticator(tm, refreshApiService))
            }

            return builder.build()
        } catch (e: Exception) {
            Log.e(TAG, "Error creando OkHttpClient", e)
            throw RuntimeException(e)
        }
    }

    private fun createRefreshApiService(): ApiService {
        if (refreshRetrofit == null) {
            Log.d(TAG, "Creando Retrofit para refresh token")

            val simpleClient = createSimpleOkHttpClient()

            refreshRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(simpleClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return refreshRetrofit!!.create(ApiService::class.java)
    }

    private fun createSimpleOkHttpClient(): OkHttpClient {
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, trustAllCerts, SecureRandom())
        val sslSocketFactory = sslContext.socketFactory

        return OkHttpClient.Builder()
            .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    fun getTokenManager(): TokenManager? = tokenManager

    fun reset() {
        Log.d(TAG, "Reseteando RetrofitClient")
        retrofit = null
        refreshRetrofit = null
        tokenManager?.clearToken()
    }
}