package com.example.likenotion.utils

import com.example.likenotion.data.remote.api.ApiService
import com.example.likenotion.data.remote.connection.RetrofitClient

object ApiServiceUtil {
    fun getApiService(): ApiService {
        return RetrofitClient.createApiService()
    }
}