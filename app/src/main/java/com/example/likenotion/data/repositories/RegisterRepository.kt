package com.example.likenotion.data.repositories

import com.example.likenotion.data.remote.dto.request.UserRegisterRequest

interface RegisterRepository {
    suspend fun register(request: UserRegisterRequest): Boolean
}