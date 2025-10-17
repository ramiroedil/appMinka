package com.example.likenotion.data.remote.api

import com.example.likenotion.data.remote.dto.request.ChangePasswordRequest
import com.example.likenotion.data.remote.dto.request.LoginRequest
import com.example.likenotion.data.remote.dto.request.RefreshtokenRequest
import com.example.likenotion.data.remote.dto.request.UserRegisterRequest
import com.example.likenotion.data.remote.dto.response.ChangePasswordResponse
import com.example.likenotion.data.remote.dto.response.LoginResponse
import com.example.likenotion.data.remote.dto.response.RefreshResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("usuario/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @POST("usuario/register")
    suspend fun register(@Body registerRequest: UserRegisterRequest): Response<Unit>

    @POST("usuario/refresh-token")
    suspend fun refreshToken(@Body token: RefreshtokenRequest): Response<RefreshResponse>

    @POST("usuario/pass/{id}")
    suspend fun changePassword(@Path("id") userId: Int, @Body request: ChangePasswordRequest): Response<ChangePasswordResponse>
}
