package com.example.likenotion.data.remote.connection

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

class ForceCacheInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        //Log.d("SimpleCacheInterceptor", "URL: ${request.url}")
        //Log.d("SimpleCacheInterceptor", "Original Content-Length: ${response.header("Content-Length")}")
        //Log.d("SimpleCacheInterceptor", "Original Cache-Control: ${response.header("Cache-Control")}")

        return response.newBuilder()
            .removeHeader("Cache-Control")
            .removeHeader("Pragma")
            .removeHeader("Expires")
            .removeHeader("Vary")
            .removeHeader("ETag")
            .removeHeader("Last-Modified")

            .header("Cache-Control", "public, only-if-cached, max-stale=604800") // 7 dias

            .apply {
                val contentLength = response.header("Content-Length")
                if (contentLength == "0") {
                    removeHeader("Content-Length")
                    Log.d("SimpleCacheInterceptor", "Removed Content-Length: 0")
                }
            }
            .build()
    }
}
