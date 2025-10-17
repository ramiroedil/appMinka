package com.example.likenotion.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class ChangePasswordResponse(
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)