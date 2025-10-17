package com.example.likenotion.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class UserData(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val name: String,
    @SerializedName("paterno") val fLastName: String,
    @SerializedName("materno") val sLastName: String,
    @SerializedName("email") val userName: String,
    @SerializedName("telefono") val phone: String,
    @SerializedName("has_access") val hasAccess: Boolean
)