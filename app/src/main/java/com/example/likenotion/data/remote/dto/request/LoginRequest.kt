package com.example.likenotion.data.remote.dto.request

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val username: String,
    @SerializedName("password") val password: String
)
