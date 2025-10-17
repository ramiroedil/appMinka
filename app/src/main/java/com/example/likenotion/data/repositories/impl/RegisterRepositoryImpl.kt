package com.example.likenotion.data.repositories.impl

import com.example.likenotion.data.remote.api.ApiService
import com.example.likenotion.data.remote.dto.request.UserRegisterRequest
import com.example.likenotion.data.repositories.RegisterRepository

class RegisterRepositoryImpl(private val apiService: ApiService) : RegisterRepository {
    override suspend fun register(request: UserRegisterRequest): Boolean {
        val response = apiService.register(request)
        return response.isSuccessful
    }
}