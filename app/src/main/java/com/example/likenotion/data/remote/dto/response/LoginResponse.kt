package com.example.likenotion.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("user") val user: UserData,
    @SerializedName("token") val token: String
)