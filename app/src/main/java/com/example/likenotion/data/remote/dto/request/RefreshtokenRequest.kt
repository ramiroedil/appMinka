package com.example.likenotion.data.remote.dto.request

import com.google.gson.annotations.SerializedName

data class RefreshtokenRequest(
    @SerializedName("token") val token: String
)