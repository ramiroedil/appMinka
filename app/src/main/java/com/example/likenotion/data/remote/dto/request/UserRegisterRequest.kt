package com.example.likenotion.data.remote.dto.request

data class UserRegisterRequest(
    val nombre: String,
    val paterno: String,
    val materno: String,
    val email: String, //or email
    val telefono: String,
    val password: String
)
