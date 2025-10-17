package com.example.likenotion.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class RefreshResponse(
    @SerializedName("token") val token: String,
    val success: Boolean,
    val expiresIn: Long? = null
)
